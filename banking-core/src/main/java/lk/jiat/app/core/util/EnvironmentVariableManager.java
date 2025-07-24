package lk.jiat.app.core.util;

import java.io.InputStream;
import java.util.Properties;

public class EnvironmentVariableManager {
    private static Properties PROPERTIES = new Properties();

    static{
        try{
            InputStream inputStream = EnvironmentVariableManager.class.getClassLoader().getResourceAsStream("application.properties");
            PROPERTIES.load(inputStream);
        }catch(Exception e){
            throw new RuntimeException(e);
        }
    }

    public static String getProperty(String key){
        return PROPERTIES.getProperty(key);
    }
}
