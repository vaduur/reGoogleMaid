// SPDX-License-Identifier: GPL-3.0-only
package dev.local.ace6tdiscover;
import java.io.*;
import java.util.concurrent.TimeUnit;
import java.util.zip.ZipFile;

/** Shizuku UserService: fixed read-only inspection or the reviewed transaction. */
public final class DiscoverUserService extends IDiscoverBridge.Stub {
    public DiscoverUserService(){}
    public DiscoverUserService(android.content.Context ignored){}
    private String run(String... command)throws Exception{
        if(android.os.Process.myUid()!=2000)throw new SecurityException("Shizuku must run in ADB mode");
        Process p=new ProcessBuilder(command).redirectErrorStream(true).start();
        if(!p.waitFor(50,TimeUnit.SECONDS)){p.destroyForcibly();throw new IOException("Timeout; detached restoration remains active");}
        String out=new String(p.getInputStream().readNBytes(24576),java.nio.charset.StandardCharsets.UTF_8);
        return "EXIT="+p.exitValue()+"\n"+out;
    }
    @Override public String inspect(){try{return run("/system/bin/sh","-c","printf 'pid='; pidof com.android.launcher; printf 'native='; if dumpsys activity services com.google.android.googlequicksearchbox 2>/dev/null | grep 'DrawerOverlayService c:com.android.launcher' >/dev/null; then echo 1; else echo 0; fi");}catch(Exception e){return "ERROR "+e.getClass().getSimpleName()+" "+e.getMessage();}}
    @Override public synchronized String restore(String apkPath){
        try{
            File apk=new File(apkPath);
            if(!apkPath.startsWith("/data/app/")||!apkPath.endsWith("/base.apk")||!apk.isFile())throw new SecurityException("Installed application required");
            File work=new File("/data/local/tmp/regooglemaid-discover17");
            if(!work.isDirectory()&&!work.mkdir())throw new IOException("Cannot create work directory");
            if(android.system.Os.stat(work.getPath()).st_uid!=2000)throw new SecurityException("Unexpected directory owner");
            android.system.Os.chmod(work.getPath(),0700);
            if(new File(work,"lock").exists())return "ERROR_TRANSACTION_LOCKED";
            try(ZipFile zip=new ZipFile(apk)){
                for(String name:new String[]{"bootstrap17.sh","discover17.xml"}){
                    var entry=zip.getEntry("assets/"+name);if(entry==null||entry.getSize()>20000)throw new SecurityException("Unexpected asset");
                    try(InputStream in=zip.getInputStream(entry);OutputStream out=new FileOutputStream(new File(work,name))){in.transferTo(out);}
                    android.system.Os.chmod(new File(work,name).getPath(),0600);
                }
            }
            String result=run("/system/bin/sh",new File(work,"bootstrap17.sh").getPath(),apkPath);
            try(var out=new FileOutputStream(new File(work,"last-result.txt"))){out.write(result.getBytes(java.nio.charset.StandardCharsets.UTF_8));}
            return result;
        }catch(Exception e){return "ERROR "+e.getClass().getSimpleName()+" "+e.getMessage();}
    }
    @Override public void destroy(){System.exit(0);}
}
