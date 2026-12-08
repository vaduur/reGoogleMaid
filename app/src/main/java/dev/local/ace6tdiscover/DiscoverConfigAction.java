// SPDX-License-Identifier: GPL-3.0-only
package dev.local.ace6tdiscover;
import java.lang.reflect.*;

/** Fixed vendor operation used only by the bounded ColorOS 17 transaction. */
public final class DiscoverConfigAction {
    private static Object call(Object o,String n,Class<?>[] types,Object... args)throws Exception{
        Method m=o.getClass().getMethod(n,types);m.setAccessible(true);return m.invoke(o,args);
    }
    public static void main(String[] args){
        try{
            if(android.os.Process.myUid()!=2000)throw new IllegalStateException("Shell mode required");
            android.os.Looper.prepareMainLooper();
            String value;
            if(args.length==1&&args[0].equals("restore"))value="CN";
            else if(args.length==2&&args[0].equals("apply")&&args[1].matches("[0-9]{1,10}")){
                int id=Integer.parseInt(args[1]);
                Object pm=Class.forName("android.app.AppGlobals").getMethod("getPackageManager").invoke(null);
                Object installer=call(pm,"getPackageInstaller",new Class<?>[0]);
                Object info=call(installer,"getSessionInfo",new Class<?>[]{int.class},id);
                if(info==null||!"dev.local.maidconfigstage".equals(info.getClass().getField("appPackageName").get(info)))throw new IllegalStateException("Not a Maid staging session");
                value="../../../data/app/vmdl"+id+".tmp";
            }else throw new IllegalArgumentException("Invalid operation");
            Class<?> api=Class.forName("com.oplus.content.OplusFeatureConfigManager");
            Object manager=api.getMethod("getInstance").invoke(null);
            api.getMethod("notifyFeaturesUpdate",String.class,String.class).invoke(manager,"countrySwitch",value);
            System.out.println("FEATURE_UPDATE_SENT");
        }catch(Throwable e){System.out.println("ERROR_FEATURE_UPDATE "+e.getClass().getSimpleName());System.exit(1);}
    }
}
