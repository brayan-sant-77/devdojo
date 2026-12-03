package academy.devdojo.javacore.ZZGconcorrencia.test;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

class Worker implements Runnable {
    private String name;
    // Referência para a trava explícita (Lock) que será compartilhada entre todas as threads
    private ReentrantLock lock;

    public Worker(String name, ReentrantLock lock) {
        this.name = name;
        this.lock = lock;
    }

    @Override
    public void run() {
        // Adquire o lock. Se outra thread já estiver com ele, a thread atual fica bloqueada
        // aguardando na fila até que o lock seja liberado.
        // Diferente do bloco 'synchronized', o lock manual exige liberação explícita.
        lock.lock();

        // O bloco try-finally é uma BOA PRÁTICA OBRIGATÓRIA ao usar ReentrantLock.
        // Ele garante que, mesmo se ocorrer uma exceção no meio do código, o lock será liberado no 'finally'.
        try {
            // Verifica se a thread atual realmente detém a posse deste lock neste momento.
            // Útil para validações de segurança em métodos auxiliares que exigem estar dentro de uma área sincronizada.
            if (lock.isHeldByCurrentThread()) {
                System.out.printf("Thread: %s entrou em uma sessão crítica %n", name);
            }

            // Retorna uma estimativa de quantas threads estão aguardando na fila para conseguir pegar este lock.
            // (Nota: é um valor estimado porque o estado das threads muda dinamicamente).
            System.out.printf("Threads esperando na fila: %d %n", lock.getQueueLength());

            System.out.printf("Thread %s vai esperar 2s%n", name);

            // Simula um processamento pesado. Importante: o método sleep() NÃO libera o lock!
            // Todas as outras threads continuam bloqueadas aguardando esses 2 segundos.
            Thread.sleep(2000);

            System.out.printf("Thread %s finalizou a espera%n", name);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            // Libera o lock para que a próxima thread da fila possa assumir o controle.
            // Se você esquecer esta linha, causará um Deadlock eterno para as threads restantes.
            lock.unlock();
        }
    }
}

public class ReentrantLockTest01 {
    public static void main(String[] args) {
        // Instancia o ReentrantLock passando 'true' no construtor (Política de Justiça / Fairness).
        // fairness = true: garante que o lock será entregue para a thread que está esperando há mais tempo (ordem FIFO).
        // fairness = false (padrão): o agendador da JVM decide quem pega o lock (mais rápido, mas pode gerar "starvation" - inanição de threads).
        ReentrantLock lock = new ReentrantLock(true);

        // Todas as 7 threads recebem a MESMA instância do objeto 'lock' para competirem pelo mesmo recurso.
        new Thread(new Worker("A", lock)).start();
        new Thread(new Worker("B", lock)).start();
        new Thread(new Worker("C", lock)).start();
        new Thread(new Worker("D", lock)).start();
        new Thread(new Worker("E", lock)).start();
        new Thread(new Worker("F", lock)).start();
        new Thread(new Worker("G", lock)).start();
    }
}