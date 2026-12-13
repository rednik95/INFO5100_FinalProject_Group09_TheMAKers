/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package business.util;

import business.ConfigureASystem;
import business.EcoSystem;
import com.db4o.Db4oEmbedded;
import com.db4o.ObjectContainer;
import com.db4o.ObjectSet;
import com.db4o.config.EmbeddedConfiguration;
import com.db4o.ta.TransparentPersistenceSupport;
import java.nio.file.Paths;

/**
 *
 * @author Kinder Izzo Celemin
 */
public class DB4OUtil {

    private static final String FILENAME = Paths.get("DataBank.db4o").toAbsolutePath().toString();
    private static DB4OUtil dB4OUtil;

    public synchronized static DB4OUtil getInstance() {
        if (dB4OUtil == null) {
            dB4OUtil = new DB4OUtil();
        }
        return dB4OUtil;
    }

    private ObjectContainer createConnection() {
        EmbeddedConfiguration config = Db4oEmbedded.newConfiguration();
        config.common().add(new TransparentPersistenceSupport());
        config.common().activationDepth(Integer.MAX_VALUE);
        config.common().updateDepth(Integer.MAX_VALUE);
        config.common().objectClass(EcoSystem.class).cascadeOnUpdate(true);
        return Db4oEmbedded.openFile(config, FILENAME);
    }

    public synchronized void storeSystem(EcoSystem system) {
        ObjectContainer conn = createConnection();
        try {
            system.saveIdCounters();
            conn.store(system);
            conn.commit();
        } finally {
            conn.close();
        }
    }

    public EcoSystem retrieveSystem() {
        ObjectContainer conn = createConnection();
        try {
            ObjectSet<EcoSystem> systems = conn.query(EcoSystem.class);
            EcoSystem system;
            if (systems.isEmpty()) {
                system = ConfigureASystem.configure(); // First run: seed with Java Faker
            } else {
                system = systems.get(systems.size() - 1);
                system.restoreIdCounters();
            }
            return system;
        } finally {
            conn.close();
        }
    }
}
