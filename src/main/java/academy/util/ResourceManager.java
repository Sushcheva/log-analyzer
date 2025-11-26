package academy.util;

import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ResourceManager implements AutoCloseable {
    private static final Logger logger = LogManager.getLogger(ResourceManager.class);
    private final List<AutoCloseable> resources = new ArrayList<>();

    public <T extends AutoCloseable> T register(T resource) {
        resources.add(resource);
        return resource;
    }

    @Override
    public void close() {
        for (AutoCloseable resource : resources) {
            try {
                if (resource != null) {
                    resource.close();
                }
            } catch (Exception e) {
                logger.warn("Failed to close resource: {}", e.getMessage());
            }
        }
    }
}
