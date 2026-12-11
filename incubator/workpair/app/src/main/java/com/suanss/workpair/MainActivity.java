package com.suanss.workpair;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.graphics.pdf.PdfRenderer;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import android.text.*;
import android.text.InputFilter;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;

public final class MainActivity extends androidx.activity.ComponentActivity {
    private static final int TEAL = Color.rgb(8,127,114), INK = Color.rgb(31,53,47);
    private static final int MUTED = Color.rgb(103,119,109), PAPER = Color.rgb(246,245,240);
    private static final int PICK = 11, CAPTURE = 12, SAVE_PDF = 13, BACKUP = 14, RESTORE = 15;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final ArrayList<Bitmap> displayed = new ArrayList<>();
    private LinearLayout root;
    private ReportStore store;
    private String screen = "home", projectId = "", photoPair = "", slot = "before", cameraPath = "";
    private String filter = "";
    private File report;
    private boolean busy;
    private boolean saveFailed;
    private final Runnable saveTask = this::persist;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        store = new ReportStore(this);
        if (state != null) {
            screen = state.getString("screen", "home"); projectId = state.getString("project", "");
            photoPair = state.getString("photoPair", ""); slot = state.getString("slot", "before");
            cameraPath = state.getString("camera", "");
            String path = state.getString("report", "");
            if (!path.isEmpty()) report = new File(path);
        }
        root = column(); root.setBackgroundColor(PAPER);
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.ime());
                root.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            } else {
                root.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(), insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            }
            return insets;
        });
        setContentView(root);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        render();
        getOnBackPressedDispatcher().addCallback(this, new androidx.activity.OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { handleBack(); }
        });
    }
    private Project current() { return store.find(projectId); }
    private int dp(float value) { return Math.round(getResources().getDisplayMetrics().density * value); }
    private LinearLayout column() { LinearLayout layout = new LinearLayout(this); layout.setOrientation(LinearLayout.VERTICAL); return layout; }
    private LinearLayout row() { LinearLayout layout = new LinearLayout(this); layout.setOrientation(LinearLayout.HORIZONTAL); layout.setGravity(Gravity.CENTER_VERTICAL); return layout; }
    private GradientDrawable background(int color, int stroke) {
        GradientDrawable shape = new GradientDrawable(); shape.setColor(color); shape.setCornerRadius(dp(18));
        if (stroke != 0) shape.setStroke(dp(1), stroke);
        return shape;
    }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this); view.setText(value); view.setTextSize(size); view.setTextColor(color);
        view.setFontFeatureSettings("kern"); view.setLineSpacing(dp(3), 1);
        if (bold) view.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        return view;
    }
    private void space(LinearLayout parent, int height) { View view = new View(this); parent.addView(view, new LinearLayout.LayoutParams(1, dp(height))); }
    private Button button(String value, boolean primary, Runnable action) {
        Button view = new Button(this); view.setText(value); view.setAllCaps(false); view.setTextSize(15);
        view.setTextColor(primary ? Color.WHITE : TEAL); view.setMinHeight(dp(48));
        view.setPadding(dp(14), dp(8), dp(14), dp(8));
        view.setBackground(background(primary ? TEAL : Color.WHITE, primary ? 0 : Color.rgb(213,224,215)));
        view.setOnClickListener(v -> action.run());
        return view;
    }
    private void addButton(LinearLayout parent, String title, boolean primary, Runnable action) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(50)); params.topMargin = dp(10);
        parent.addView(button(title, primary, action), params);
    }
    private LinearLayout card(LinearLayout parent) {
        LinearLayout panel = column(); panel.setPadding(dp(18),dp(18),dp(18),dp(18));
        panel.setBackground(background(Color.WHITE, Color.rgb(226,231,223)));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1,-2); params.topMargin = dp(14);
        parent.addView(panel,params); return panel;
    }
    private LinearLayout body() {
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true);
        root.addView(scroll, new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout content = column(); content.setPadding(dp(22),dp(12),dp(22),dp(28));
        scroll.addView(content); return content;
    }
    private void header(String title, String action, Runnable run) {
        LinearLayout bar = row(); bar.setPadding(dp(22),dp(18),dp(22),dp(10));
        TextView name = text(title,21,INK,true); bar.addView(name,new LinearLayout.LayoutParams(0,-2,1));
        if (action != null) bar.addView(button(action,false,run),new LinearLayout.LayoutParams(-2,dp(46)));
        root.addView(bar);
    }
    private void clear() {
        root.removeAllViews();
        for (Bitmap bitmap : displayed) if (!bitmap.isRecycled()) bitmap.recycle();
        displayed.clear();
    }
    private void render() {
        clear();
        if (!store.loadError.isEmpty()) { screen = "settings"; }
        if (screen.equals("edit") && current() == null) screen = "home";
        if (screen.equals("preview") && (current() == null || report == null || !report.isFile())) screen = current() == null ? "home" : "edit";
        switch (screen) { case "edit" -> editor(); case "preview" -> preview(); case "settings" -> settings(); default -> home(); }
    }
    private void home() {
        screen = "home";
        header("WorkPair", "Settings", () -> { persist(); screen="settings"; render(); });
        LinearLayout content = body();
        content.addView(text("THE WORK. CLEARLY SHOWN.",11,TEAL,true)); space(content,8);
        content.addView(text("From job photos\nto a finished report.",30,INK,true)); space(content,10);
        content.addView(text("Pair before and after photos. Add your notes. Send one clear report.",15,MUTED,false));
        addButton(content,"+  New work report",true,this::createProject);
        EditText search = new EditText(this); search.setSingleLine(true); search.setHint("Search by job or client");
        search.setText(filter); search.setTextSize(15); search.setPadding(dp(12),dp(14),dp(12),dp(14));
        content.addView(search,new LinearLayout.LayoutParams(-1,dp(60)));
        LinearLayout list = column(); content.addView(list);
        populateReports(list);
        search.addTextChangedListener(watcher(value -> { filter=value; populateReports(list); }));
        {
            LinearLayout empty = card(content);
            empty.addView(text("See what you will send",19,INK,true)); space(empty,7);
            empty.addView(text("Try a clearly labeled example, or start with photos from your own job.",14,MUTED,false));
            addButton(empty,"Open sample report",false,this::createDemo);
        }
        space(content,20);
        content.addView(text("Local beta · No account · No ads\nPhotos stay on this device until you share or back up.",12,MUTED,false));
    }
    private void populateReports(LinearLayout list) {
        list.removeAllViews();
        ArrayList<Project> sorted = new ArrayList<>(store.projects);
        sorted.sort((a,b)->Long.compare(b.updated,a.updated));
        String query = filter.toLowerCase(Locale.ROOT);
        for (Project project : sorted) {
            if (!(project.title + " " + project.client).toLowerCase(Locale.ROOT).contains(query)) continue;
            LinearLayout panel = card(list);
            panel.addView(text(project.demo ? "SAMPLE / ILLUSTRATIONS" : "WORK REPORT",10,TEAL,true)); space(panel,6);
            panel.addView(text(project.title.trim().isEmpty()?"Untitled work report":project.title,20,INK,true)); space(panel,6);
            panel.addView(text((project.client.trim().isEmpty()?"No client name":project.client)+" · "+project.date,13,MUTED,false));
            space(panel,8); panel.addView(text(ReportRules.readableCount(project.pairs.size())+"  /  "+project.photoCount()+" photos",12,MUTED,false));
            addButton(panel,"Open report",false,()->{projectId=project.id;screen="edit";render();});
        }
        if (list.getChildCount()==0 && !filter.isEmpty()) list.addView(text("No reports match this search.",14,MUTED,false));
    }
    private void createProject() {
        if (store.projects.size()>=ReportRules.MAX_PROJECTS) { message("Back up and remove old reports before creating more."); return; }
        Project project = new Project(); project.pairs.add(new Project.Pair());
        store.projects.add(project); projectId=project.id; persist(); screen="edit"; render();
    }
    private void createDemo() {
        if (store.projects.size()>=ReportRules.MAX_PROJECTS) return;
        perform("Preparing the sample…", () -> {
            Project project = new Project(); project.title="Kitchen sink repair — sample";project.client="Example customer";project.demo=true;
            Project.Pair pair = new Project.Pair(); pair.title="Leaking connection";
            pair.notes="Demonstration only. These drawings show where a before and an after photo go. For a real report, add your own photos and describe the work you performed.";
            pair.before=Photos.demoPhoto(store,false);pair.after=Photos.demoPhoto(store,true);project.pairs.add(pair);return project;
        }, project -> {store.projects.add(project);projectId=project.id;persist();screen="edit";render();});
    }
    private TextWatcher watcher(Consumer<String> update) {
        return new TextWatcher(){ public void beforeTextChanged(CharSequence s,int start,int count,int after){} public void onTextChanged(CharSequence s,int start,int before,int count){update.accept(s.toString());} public void afterTextChanged(Editable e){} };
    }
    private EditText field(LinearLayout parent,String label,String value,int max,boolean multiline,Consumer<String> update) {
        space(parent,13); parent.addView(text(label,12,MUTED,true));
        EditText input = new EditText(this);input.setTextSize(16);input.setTextColor(INK);input.setText(value);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(max)});input.setSingleLine(!multiline);
        if (multiline) {input.setMinLines(2);input.setMaxLines(7);input.setGravity(Gravity.TOP);}
        parent.addView(input,new LinearLayout.LayoutParams(-1,-2));
        input.addTextChangedListener(watcher(text->{update.accept(text);changed();}));return input;
    }
    private void changed() { if(current()!=null)current().updated=System.currentTimeMillis();handler.removeCallbacks(saveTask);handler.postDelayed(saveTask,400); }
    private void persist() {
        handler.removeCallbacks(saveTask);
        if(store==null || busy || !store.loadError.isEmpty())return;
        try {store.save();saveFailed=false;}
        catch(IOException error){if(!saveFailed){message("Could not save your changes. Free device space and try again.");saveFailed=true;}}
    }
    private void editor() {
        Project project=current();header("Work report","Back",this::goHome);
        LinearLayout content=body();
        if(project.demo)content.addView(text("DEMO · Sample illustrations, not client work",12,TEAL,true));
        field(content,"JOB TITLE",project.title,120,false,value->project.title=value);
        field(content,"PREPARED FOR",project.client,160,false,value->project.client=value);
        field(content,"REPORT DATE (editable)",project.date,40,false,value->project.date=value);
        space(content,8);content.addView(text("Work items",23,INK,true));
        for(Project.Pair pair:project.pairs){
            LinearLayout panel=card(content);
            field(panel,"ITEM TITLE",pair.title,120,false,value->pair.title=value);
            LinearLayout photos=row();space(panel,12);panel.addView(photos,new LinearLayout.LayoutParams(-1,-2));
            photoCard(photos,pair,true);photoCard(photos,pair,false);
            field(panel,"WORK NOTES",pair.notes,ReportRules.MAX_NOTES,true,value->pair.notes=value);
            Button remove=button("Remove item",false,()->new AlertDialog.Builder(this).setTitle("Remove this work item?").setMessage("This removes the item from this report. Your original phone photos are unchanged.").setNegativeButton("Keep",null).setPositiveButton("Remove",(d,w)->{project.pairs.remove(pair);changed();persist();render();}).show());
            LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(-1,dp(46));params.topMargin=dp(10);panel.addView(remove,params);
        }
        addButton(content,"+  Add work item",false,()->{if(project.pairs.size()>=ReportRules.MAX_PAIRS){message("This beta supports up to 40 items per report.");return;}project.pairs.add(new Project.Pair());changed();persist();render();});
        addButton(content,"Preview & share report",true,this::generate);
        addButton(content,"Delete report",false,()->new AlertDialog.Builder(this).setTitle("Delete this report?").setMessage("Its record will be removed from this device. Export a backup first if you need to keep it.").setNegativeButton("Keep",null).setPositiveButton("Delete",(d,w)->{store.projects.remove(project);persist();goHome();}).show());
    }
    private void photoCard(LinearLayout parent,Project.Pair pair,boolean before) {
        LinearLayout panel=column();LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(0,-2,1);
        params.setMargins(before?0:dp(5),0,before?dp(5):0,0);parent.addView(panel,params);
        panel.addView(text(before?"BEFORE":"AFTER",11,before?MUTED:TEAL,true));space(panel,6);
        String name=before?pair.before:pair.after;ImageView image=new ImageView(this);image.setScaleType(ImageView.ScaleType.FIT_CENTER);image.setBackground(background(Color.rgb(237,241,233),0));
        image.setContentDescription(before?"Before photo":"After photo");panel.addView(image,new LinearLayout.LayoutParams(-1,dp(145)));
        if(!name.isEmpty())try{Bitmap bitmap=Photos.decode(store.photo(name),500);if(bitmap!=null){displayed.add(bitmap);image.setImageBitmap(bitmap);}else message("A photo could not be displayed. Add it again.");}catch(IOException ignored){ }
        addButton(panel,name.isEmpty()?"Add photo":"Replace",false,()->choosePhoto(pair.id,before));
        if(!name.isEmpty())addButton(panel,"Clear",false,()->{if(before)pair.before="";else pair.after="";changed();persist();render();});
    }
    private void choosePhoto(String pairId,boolean before){
        photoPair=pairId;slot=before?"before":"after";persist();
        new AlertDialog.Builder(this).setTitle(before?"Before photo":"After photo").setItems(new String[]{"Choose existing photo","Take a photo"},(d,which)->{
            try{
                if(which==0){Intent intent=new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("image/*").addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(intent,PICK);}
                else{
                    File directory=new File(getCacheDir(),"capture");if(!directory.isDirectory()&&!directory.mkdirs())throw new IOException("Camera storage is unavailable");
                    File capture=new File(directory,ReportRules.id()+".jpg");cameraPath=capture.getPath();Uri uri=ShareProvider.uri(this,capture);
                    Intent intent=new Intent(MediaStore.ACTION_IMAGE_CAPTURE).putExtra(MediaStore.EXTRA_OUTPUT,uri).addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION|Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    intent.setClipData(ClipData.newRawUri("Capture photo",uri));startActivityForResult(intent,CAPTURE);
                }
            }catch(Exception error){message("Could not open the photo app. Try choosing an existing photo.");}
        }).show();
    }
    private void generate(){
        Project project=current();if(project==null)return;
        if(project.pairs.isEmpty()||project.photoCount()==0){message("Add at least one photo before previewing.");return;}
        if(project.title.trim().isEmpty()){message("Give this job a title before exporting.");return;}
        try{Project copy=project.copy();String company=store.company;perform("Building your report…",()->ReportExporter.pdf(getCacheDir(),store,copy,company),file->{report=file;screen="preview";render();});}
        catch(Exception error){message("The report could not be prepared.");}
    }
    private void preview(){
        header("Ready to send","Edit",()->{screen="edit";render();});LinearLayout content=body();
        content.addView(text(current().title,25,INK,true));space(content,6);
        content.addView(text("Review the report before sharing. The date is the report date, not a verified photo capture time.",13,MUTED,false));
        addButton(content,"Share PDF",true,()->shareFiles(new ArrayList<>(Collections.singletonList(report)),"application/pdf"));
        addButton(content,"Save PDF to device",false,()->{
            Intent intent=new Intent(Intent.ACTION_CREATE_DOCUMENT).setType("application/pdf").addCategory(Intent.CATEGORY_OPENABLE).putExtra(Intent.EXTRA_TITLE,ReportRules.exportName(current().title));
            try{startActivityForResult(intent,SAVE_PDF);}catch(ActivityNotFoundException error){message("No document-saving app is available.");}
        });
        addButton(content,"Share report pages as images",false,()->perform("Preparing report images…",()->ReportExporter.pageImages(report,getCacheDir()),files->shareFiles(files,"image/jpeg")));
        try(ParcelFileDescriptor fd=ParcelFileDescriptor.open(report,ParcelFileDescriptor.MODE_READ_ONLY);PdfRenderer renderer=new PdfRenderer(fd)){
            space(content,14);content.addView(text(renderer.getPageCount()+" page(s) · A4 report",12,MUTED,true));
            int limit=Math.min(3,renderer.getPageCount());
            for(int i=0;i<limit;i++)try(PdfRenderer.Page page=renderer.openPage(i)){
                Bitmap bitmap=Bitmap.createBitmap(page.getWidth(),page.getHeight(),Bitmap.Config.ARGB_8888);bitmap.eraseColor(Color.WHITE);page.render(bitmap,null,null,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);displayed.add(bitmap);
                ImageView image=new ImageView(this);image.setImageBitmap(bitmap);image.setAdjustViewBounds(true);image.setContentDescription("Report preview page "+(i+1));
                LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(-1,-2);params.topMargin=dp(14);content.addView(image,params);
            }
            if(renderer.getPageCount()>limit){space(content,12);content.addView(text("Preview shows the first 3 pages. The PDF includes all "+renderer.getPageCount()+" pages.",13,MUTED,false));}
        }catch(Exception error){content.addView(text("Preview could not be opened. Return to the editor and try again.",14,INK,false));}
    }
    private void shareFiles(ArrayList<File> files,String type){
        if(files.isEmpty())return;ArrayList<Uri> uris=new ArrayList<>();for(File file:files)uris.add(ShareProvider.uri(this,file));
        Intent intent=new Intent(files.size()==1?Intent.ACTION_SEND:Intent.ACTION_SEND_MULTIPLE).setType(type).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        if(files.size()==1)intent.putExtra(Intent.EXTRA_STREAM,uris.get(0));else intent.putParcelableArrayListExtra(Intent.EXTRA_STREAM,uris);
        ClipData clip=ClipData.newUri(getContentResolver(),"Work report",uris.get(0));for(int i=1;i<uris.size();i++)clip.addItem(new ClipData.Item(uris.get(i)));intent.setClipData(clip);
        try{startActivity(Intent.createChooser(intent,"Send work report"));}catch(ActivityNotFoundException error){message("No compatible sharing app is available.");}
    }
    private void settings(){
        header("Settings","Back",()->{if(store.loadError.isEmpty())goHome();else message("Restore a backup to recover saved reports.");});LinearLayout content=body();
        if(!store.loadError.isEmpty()){LinearLayout warning=card(content);warning.addView(text(store.loadError,15,Color.rgb(148,65,43),true));}
        else field(content,"BUSINESS NAME (optional)",store.company,120,false,value->store.company=value);
        LinearLayout backup=card(content);backup.addView(text("Keep a copy",21,INK,true));space(backup,8);
        backup.addView(text("Reports live on this device. Uninstalling the app removes them. A backup includes your reports and photo copies; save it somewhere you trust.",14,MUTED,false));
        if(store.loadError.isEmpty())addButton(backup,"Export all reports & photos",true,()->{
            persist();Intent intent=new Intent(Intent.ACTION_CREATE_DOCUMENT).setType("application/zip").addCategory(Intent.CATEGORY_OPENABLE).putExtra(Intent.EXTRA_TITLE,"workpair-backup.zip");
            try{startActivityForResult(intent,BACKUP);}catch(ActivityNotFoundException error){message("No document-saving app is available.");}
        });
        addButton(backup,"Restore a backup",false,()->new AlertDialog.Builder(this).setTitle("Replace local reports?").setMessage("A valid backup replaces the report list and business name on this device. Export your current reports first. An invalid backup will leave your current records unchanged.").setNegativeButton("Cancel",null).setPositiveButton("Choose backup",(d,w)->{
            Intent intent=new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("*/*").addCategory(Intent.CATEGORY_OPENABLE);try{startActivityForResult(intent,RESTORE);}catch(ActivityNotFoundException error){message("No file picker is available.");}
        }).show());
        LinearLayout about=card(content);about.addView(text("About this beta",20,INK,true));space(about,8);
        about.addView(text("WorkPair 0.1.0\n\nThis test build is free. It contains no purchase flow, advertising, analytics SDK, account, or app-operated cloud upload. It requests no location or broad photo-library permission.\n\nOnly photos you select are copied into private app storage, resized to at most 2,000 pixels on the longest side and saved as JPEG without source metadata. Original phone files are unchanged.\n\nSharing, saving and backups send files to the destination you choose. Your chosen apps or storage providers may have their own data practices.",14,MUTED,false));
    }
    private <T> void perform(String label,Callable<T> task,Consumer<T> success){
        if(busy)return;persist();busy=true;clear();header("WorkPair",null,null);LinearLayout panel=body();space(panel,60);panel.addView(new ProgressBar(this));space(panel,20);panel.addView(text(label,18,INK,true));
        worker.submit(()->{try{T result=task.call();handler.post(()->{if(isDestroyed())return;busy=false;success.accept(result);});}catch(Exception error){handler.post(()->{if(isDestroyed())return;busy=false;render();message(error.getMessage()==null?"This action could not be completed.":error.getMessage());});}});
    }
    @Override public void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);if(result!=RESULT_OK)return;
        Uri uri=data==null?null:data.getData();
        if(request==PICK||request==CAPTURE){
            Project project=current();Project.Pair pair=project==null?null:project.find(photoPair);if(pair==null)return;
            File capture=request==CAPTURE&&!cameraPath.isEmpty()?new File(cameraPath):null;
            Uri source=capture==null?uri:Uri.fromFile(capture);if(source==null)return;
            String destinationSlot=slot;
            perform("Saving your photo…",()->{try{return Photos.importPhoto(this,source,store);}finally{if(capture!=null)capture.delete();}},name->{if(destinationSlot.equals("before"))pair.before=name;else pair.after=name;project.updated=System.currentTimeMillis();persist();screen="edit";render();});
        }else if(request==SAVE_PDF&&uri!=null&&report!=null){
            Uri destination=uri;File source=report;perform("Saving the PDF…",()->{try(OutputStream output=getContentResolver().openOutputStream(destination)){if(output==null)throw new IOException("The selected destination is unavailable");Files.copy(source.toPath(),output);}return true;},done->{render();message("PDF saved.");});
        }else if(request==BACKUP&&uri!=null){
            Uri destination=uri;perform("Backing up reports and photos…",()->{OutputStream output=getContentResolver().openOutputStream(destination);if(output==null)throw new IOException("The backup destination is unavailable");store.backup(output);return true;},done->{render();message("Backup saved. Keep this file safe.");});
        }else if(request==RESTORE&&uri!=null){
            Uri source=uri;perform("Checking and restoring the backup…",()->{InputStream input=getContentResolver().openInputStream(source);if(input==null)throw new IOException("The backup could not be opened");store.restore(input);return true;},done->{projectId="";screen="home";render();message("Backup restored.");});
        }
    }
    private void message(String value){Toast.makeText(this,value,Toast.LENGTH_LONG).show();}
    private void goHome(){persist();screen="home";render();}
    private void handleBack(){if(busy){message("Please wait for the current action to finish.");return;}if(!screen.equals("home")){if(screen.equals("preview")){screen="edit";render();}else if(!store.loadError.isEmpty())finish();else goHome();}else finish();}
    @Override public void onPause(){persist();super.onPause();}
    @Override public void onSaveInstanceState(Bundle state){persist();state.putString("screen",screen);state.putString("project",projectId);state.putString("photoPair",photoPair);state.putString("slot",slot);state.putString("camera",cameraPath);state.putString("report",report==null?"":report.getPath());super.onSaveInstanceState(state);}
    @Override public void onDestroy(){handler.removeCallbacks(saveTask);worker.shutdown();super.onDestroy();}
    @Override public void onConfigurationChanged(android.content.res.Configuration configuration){super.onConfigurationChanged(configuration);if(!busy)render();}
}
