// SPDX-License-Identifier: GPL-3.0-only
package dev.local.ace6tdiscover;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import rikka.shizuku.Shizuku;

final class ShizukuDiscover {
    private static final Handler MAIN=new Handler(Looper.getMainLooper());
    private static final ExecutorService IO=Executors.newSingleThreadExecutor();
    static boolean ready(){try{return Shizuku.pingBinder()&&Shizuku.getUid()==2000&&Shizuku.checkSelfPermission()==PackageManager.PERMISSION_GRANTED;}catch(Exception e){return false;}}
    static String status(){try{
        if(!Shizuku.pingBinder())return "Shizuku не запущен. Запусти его в режиме ADB и вернись сюда.";
        if(Shizuku.getUid()!=2000)return "Нужен Shizuku в режиме ADB (без root).";
        return ready()?"Shizuku запущен · режим ADB · доступ разрешён":"Shizuku запущен · разреши доступ re:GoogleMaid.";
    }catch(Exception e){return "Shizuku пока недоступен.";}}
    static void request(){if(Shizuku.pingBinder())Shizuku.requestPermission(17);}
    static void run(Context context,boolean restore,Consumer<String> result){
        if(!ready()){result.accept("ERROR "+status());return;}
        var args=new Shizuku.UserServiceArgs(new ComponentName(context,DiscoverUserService.class)).daemon(false).processNameSuffix("maid_discover").debuggable(false).version(14);
        AtomicBoolean done=new AtomicBoolean();
        String apk=context.getApplicationInfo().sourceDir;
        class Connection implements ServiceConnection {
            final AtomicBoolean invoked=new AtomicBoolean();
            void finish(String value){MAIN.post(()->{if(!done.compareAndSet(false,true))return;try{Shizuku.unbindUserService(args,this,true);}catch(Exception ignored){}result.accept(value);});}
            public void onServiceConnected(ComponentName name,IBinder binder){if(!invoked.compareAndSet(false,true))return;IO.execute(()->{if(done.get())return;try{IDiscoverBridge service=IDiscoverBridge.Stub.asInterface(binder);finish(restore?service.restore(apk):service.inspect());}catch(Exception e){finish("ERROR "+e.getClass().getSimpleName());}});}
            public void onServiceDisconnected(ComponentName name){finish("ERROR Соединение с Shizuku прервано");}
        }
        Connection connection=new Connection();
        MAIN.postDelayed(()->connection.finish("ERROR Тайм-аут Shizuku. Резервный возврат флагов выполняется независимо."),60000);
        try{Shizuku.bindUserService(args,connection);}catch(Exception e){connection.finish("ERROR "+e.getClass().getSimpleName());}
    }
}
