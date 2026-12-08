import java.util.concurrent.locks.ReentrantLock;

public class FairReentrantBankAccount {

    ReentrantLock lock = new ReentrantLock();

    public void transfer(){
        try {
            lock.lock();
            System.out.println("Transferring amount ");
            Thread.sleep(500);
            recordLedger();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally{
            lock.unlock();
        }
    }

    public void recordLedger(){
        try {
            lock.lock();
            System.out.println("Recording ledger ");
            System.out.println("Hold count " + lock.getHoldCount());
            Thread.sleep(500);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally{
            lock.unlock();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        FairReentrantBankAccount fairAccount = new FairReentrantBankAccount();
        Thread[] tarr = new Thread[4];

        for(int i = 0 ;i<tarr.length;i++){
            tarr[i]= new Thread(()-> fairAccount.transfer());
            tarr[i].start();
        }
        for(Thread t :tarr){
            t.join();
        }
    }
}
