    import java.util.concurrent.TimeUnit;
    import java.util.concurrent.locks.ReentrantLock;

    public class ReentrantDeadLockSol {

        static ReentrantLock lockA = new ReentrantLock();
        static ReentrantLock lockB = new ReentrantLock();

        public static void tryAcquire(String threadName, ReentrantLock lockA, ReentrantLock lockB) {

            while (true) {

                try {
                    Thread.sleep((long) (Math.random() * 50));
                    boolean firstLock = lockA.tryLock(2, TimeUnit.SECONDS);
                    if (firstLock) {
                        System.out.println("Thread acquired first lock " + threadName);
                        try{
                        boolean secondLock = lockB.tryLock(2, TimeUnit.SECONDS);
                        if (secondLock) {
                            try {
                                System.out.println("Thread acquired second lock " + threadName);
                                return;// exiting while loop as both locks acquired
                            } finally {
                                lockB.unlock();
                            }
                        }else{
                            System.out.println("Timed out on second lock for " + threadName);
                        }
                        }finally{
                            lockA.unlock();
                        }
                    }else{
                        System.out.println("Timed out on first lock for " + threadName);
                    }
                } catch(InterruptedException ie ){
                    System.out.println("Caught interrupted exception ");
                    Thread.currentThread().interrupt();
                    return;
                }finally{
                   // return;
                }
            }
        }
        public static void main(String[] args){
            new Thread(()-> {
                tryAcquire("Thread A",lockA,lockB);
            }).start();
            new Thread(()-> {
                tryAcquire("Thread B", lockB, lockA);
            }).start();
        }
    }
