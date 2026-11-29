import java.util.ArrayList;
import java.util.List;

abstract class Observable<T, D> {
    protected List<T> observers;
    public Observable() { observers = new ArrayList<>(); }
    public final void addObserver(T o) { observers.add(o); }
    public  final void removeObserver(T o) { observers.remove(o); }
    public abstract void notifyObservers(D data);
}

class WeatherStatiion extends Observable<Observer, Double> {
    private double temperature;
    public void setTemperature(double t) {
        if(t != temperature) {
            temperature = t;
            notifyObservers(t);
        }
    }

    @Override
    public void notifyObservers(Double d) { for(Observer o : observers) o.update(d); }
}


interface Observer { void update(double d); }

class MobileApp implements Observer {
    @Override
    public void update(double d) {
        System.out.println("[APP] recived update: " + d);   
    }
}

class IOTDevice implements Observer {
    @Override
    public void update(double d) {
        System.out.println("[IOT] recived update: " + d);   
    }
}

public class Code {
    public static void main(String[] args) {
        MobileApp app = new MobileApp();   
        IOTDevice iotDevice = new IOTDevice();   
        WeatherStatiion statiion = new WeatherStatiion();
        statiion.addObserver(app);
        statiion.addObserver(iotDevice);

        statiion.setTemperature(12);
    }
}
