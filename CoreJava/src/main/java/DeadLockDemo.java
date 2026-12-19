import static java.lang.Thread.sleep;

public class DeadLockDemo {

    public static void main(String[] args){

        final Object OBJECTA= new Object();

        final Object OBJECTB= new Object();

        new Thread(()-> {
            try {
                sleep(100);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            synchronized (OBJECTA){
                System.out.println(" Thread A , now waiting for Thread B");
                synchronized (OBJECTB){
                    System.out.println(" Thread A , done");
                }
            }
        }).start();

        new Thread(()-> {
            try {
                sleep(100);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            synchronized (OBJECTB){
                System.out.println(" Thread B , now waiting for Thread A");
                synchronized (OBJECTA){
                    System.out.println(" Thread B , done");
                }
            }
        }).start();


    }
}
