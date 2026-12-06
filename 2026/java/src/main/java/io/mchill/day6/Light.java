package io.mchill.day6;

import java.util.HashSet;
import java.util.Set;

public class Light {
    public Integer id;
    public Set<Light> connections = new HashSet<Light>();
    public Integer x;
    public Integer y;

    public Light(Integer id) {
        this.id = id;
    }

    public Integer countConnections() {
        return this.connections.size();
    }

    public void connect(Light light) {
        this.connections.add(light);
        light.connections.add(this);
    }

    public void disconnect(Light light) {
        this.connections.remove(light);
        light.connections.remove(this);
    }

    public void disconnect() {
        while (this.connections.size() > 0) {
            this.disconnect(this.connections.iterator().next());
        }
    }
}
