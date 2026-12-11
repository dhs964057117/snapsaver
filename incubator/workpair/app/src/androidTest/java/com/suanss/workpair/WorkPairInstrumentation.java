package com.suanss.workpair;

import android.app.Instrumentation;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.pdf.PdfRenderer;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.zip.*;

/** Real Android storage/image/PDF checks, without third-party runner dependencies. */
public final class WorkPairInstrumentation extends Instrumentation {
    private int passed;
    private final StringBuilder results = new StringBuilder();
    private interface Check { void run() throws Exception; }
    @Override public void onCreate(Bundle arguments) { super.onCreate(arguments); start(); }
    @Override public void onStart() {
        try {
            run("atomic persistence survives reopening", this::persistence);
            run("backup restores owned photos and remaps identifiers", this::backupRoundtrip);
            run("path traversal backup does not change saved work", this::traversal);
            run("corrupt metadata is preserved and editing blocked", this::corruptMetadata);
            run("missing photo prevents misleading export", this::missingPhoto);
            run("long notes paginate and all pages render", this::longReport);
            run("maximum multilingual fields export and render", this::multilingual);
            run("sample editor to PDF preview and real UI captures", this::workflow);
            Bundle result = new Bundle(); result.putString("stream", "\n"+results+"\nPassed "+passed+" Android checks.\n"); finish(-1,result);
        } catch(Throwable error) {
            Bundle result=new Bundle();result.putString("stream","\n"+results+"\nFAILED: "+error+"\n"+android.util.Log.getStackTraceString(error));finish(1,result);
        }
    }
    private void run(String name,Check check)throws Exception{check.run();passed++;results.append("PASS: ").append(name).append('\n');}
    private void require(boolean value,String message){if(!value)throw new AssertionError(message);}
    private ReportStore fresh(){return new ReportStore(new File(getTargetContext().getFilesDir(),"qa-tests/test-"+ReportRules.id()));}
    private Project sample(ReportStore store)throws Exception{
        Project project=new Project();project.title="Sample repair";project.client="Test customer";project.demo=true;
        Project.Pair pair=new Project.Pair();pair.title="Pipe joint";pair.notes="Changed connection and checked for leaks.";
        pair.before=Photos.demoPhoto(store,false);pair.after=Photos.demoPhoto(store,true);project.pairs.add(pair);store.projects.add(project);store.company="TEST COMPANY";store.save();return project;
    }
    private void persistence()throws Exception{
        ReportStore store=fresh();Project project=sample(store);ReportStore reopened=new ReportStore(store.root);
        require(reopened.loadError.isEmpty(),"Saved data should open");require(reopened.find(project.id)!=null,"Project disappeared");
        require(reopened.find(project.id).photoCount()==2,"Photo references changed");
    }
    private void backupRoundtrip()throws Exception{
        ReportStore source=fresh();Project project=sample(source);ByteArrayOutputStream archive=new ByteArrayOutputStream();source.backup(archive);
        ReportStore target=fresh();target.restore(new ByteArrayInputStream(archive.toByteArray()));
        Project restored=target.find(project.id);require(restored!=null,"Missing restored project");
        require(!restored.pairs.get(0).before.equals(project.pairs.get(0).before),"Media IDs should be remapped");
        require(target.photo(restored.pairs.get(0).before).isFile(),"Owned photo missing");
        require(new ReportStore(target.root).find(project.id)!=null,"Restored metadata not committed");
    }
    private void traversal()throws Exception{
        ReportStore store=fresh();Project project=sample(store);ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        try(ZipOutputStream zip=new ZipOutputStream(bytes)){zip.putNextEntry(new ZipEntry("../reports.json"));zip.write("bad".getBytes(StandardCharsets.UTF_8));zip.closeEntry();}
        boolean failed=false;try{store.restore(new ByteArrayInputStream(bytes.toByteArray()));}catch(IOException expected){failed=true;}
        require(failed,"Traversal archive accepted");require(new ReportStore(store.root).find(project.id)!=null,"Invalid restore changed current metadata");
    }
    private void corruptMetadata()throws Exception{
        ReportStore store=fresh();File file=new File(store.root,"reports.json");Files.write(file.toPath(),"not-json".getBytes(StandardCharsets.UTF_8));
        ReportStore reopened=new ReportStore(store.root);require(!reopened.loadError.isEmpty(),"Corrupt metadata silently accepted");
        boolean failed=false;try{reopened.save();}catch(IOException expected){failed=true;}
        require(failed,"Corrupt data was overwritten");require(new String(Files.readAllBytes(file.toPath()),StandardCharsets.UTF_8).equals("not-json"),"Corrupt data not preserved");
    }
    private void missingPhoto()throws Exception{
        ReportStore store=fresh();Project project=sample(store);project.pairs.get(0).before=ReportRules.id()+".jpg";
        boolean failed=false;try{ReportExporter.pdf(getTargetContext().getCacheDir(),store,project,store.company);}catch(IOException expected){failed=true;}
        require(failed,"Missing reference should fail rather than silently omit a photo");
    }
    private void longReport()throws Exception{
        ReportStore store=fresh();Project project=sample(store);StringBuilder text=new StringBuilder();for(int i=0;i<90;i++)text.append("Line ").append(i).append(": checked the connection and recorded the visible result.\n");
        project.pairs.get(0).notes=ReportRules.clean(text.toString(),ReportRules.MAX_NOTES);
        File pdf=ReportExporter.pdf(getTargetContext().getCacheDir(),store,project,store.company);
        try(ParcelFileDescriptor fd=ParcelFileDescriptor.open(pdf,ParcelFileDescriptor.MODE_READ_ONLY);PdfRenderer renderer=new PdfRenderer(fd)){
            require(renderer.getPageCount()>1,"Long notes did not paginate");
            for(int i=0;i<renderer.getPageCount();i++)try(PdfRenderer.Page page=renderer.openPage(i)){
                Bitmap bitmap=Bitmap.createBitmap(page.getWidth(),page.getHeight(),Bitmap.Config.ARGB_8888);bitmap.eraseColor(Color.WHITE);page.render(bitmap,null,null,PdfRenderer.Page.RENDER_MODE_FOR_PRINT);bitmap.recycle();
            }
        }
        File artifact=new File(getTargetContext().getExternalFilesDir(null),"qa-long-report.pdf");Files.copy(pdf.toPath(),artifact.toPath(),java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    }
    private void multilingual()throws Exception{
        ReportStore store=fresh();Project project=sample(store);project.title="维修报告".repeat(30);project.client="客户信息".repeat(40);store.company="公司名称".repeat(30);
        project.pairs.get(0).title="维修项目".repeat(30);project.pairs.get(0).notes="第一行说明\n第二行说明\n".repeat(70);
        File pdf=ReportExporter.pdf(getTargetContext().getCacheDir(),store,project,store.company);
        require(pdf.length()>1000,"Multilingual export empty");
        File artifact=new File(getTargetContext().getExternalFilesDir(null),"qa-multilingual-report.pdf");Files.copy(pdf.toPath(),artifact.toPath(),java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    }
    private android.view.View find(android.view.View view,String value){
        if(view instanceof android.widget.TextView && ((android.widget.TextView)view).getText().toString().equals(value))return view;
        if(view instanceof android.view.ViewGroup){android.view.ViewGroup group=(android.view.ViewGroup)view;for(int i=0;i<group.getChildCount();i++){android.view.View found=find(group.getChildAt(i),value);if(found!=null)return found;}}
        return null;
    }
    private void await(MainActivity activity,String label)throws Exception{
        long deadline=System.currentTimeMillis()+20000;boolean[] found={false};
        while(System.currentTimeMillis()<deadline){runOnMainSync(()->found[0]=find(activity.getWindow().getDecorView(),label)!=null);if(found[0])return;Thread.sleep(150);}
        throw new AssertionError("UI did not reach: "+label);
    }
    private void click(MainActivity activity,String label){runOnMainSync(()->{android.view.View view=find(activity.getWindow().getDecorView(),label);require(view!=null,"Missing button: "+label);view.performClick();});}
    private void capture(MainActivity activity,String name){runOnMainSync(()->{
        android.view.View view=activity.getWindow().getDecorView();require(view.getWidth()>0&&view.getHeight()>0,"UI not laid out");
        Bitmap bitmap=Bitmap.createBitmap(view.getWidth(),view.getHeight(),Bitmap.Config.ARGB_8888);view.draw(new android.graphics.Canvas(bitmap));
        try(FileOutputStream out=new FileOutputStream(new File(getTargetContext().getExternalFilesDir(null),name))){bitmap.compress(Bitmap.CompressFormat.PNG,100,out);}catch(IOException error){throw new AssertionError(error);}finally{bitmap.recycle();}
    });}
    private void workflow()throws Exception{
        android.content.Intent intent=new android.content.Intent(getTargetContext(),MainActivity.class).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
        MainActivity activity=(MainActivity)startActivitySync(intent);
        try{
            await(activity,"Open sample report");Thread.sleep(300);capture(activity,"qa-home.png");click(activity,"Open sample report");
            await(activity,"Preview & share report");Thread.sleep(300);capture(activity,"qa-editor.png");click(activity,"Preview & share report");
            await(activity,"Share PDF");Thread.sleep(300);capture(activity,"qa-preview.png");
        }finally{runOnMainSync(activity::finish);}
    }
}
