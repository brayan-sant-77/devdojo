package academy.devdojo.javacore.ZZGconcorrencia.test;

// vamos imaginar que estamos desenvolvendo um jogo onde precisamos usar threads para criar a quantidade de monstros
// e outra que conte esses monstros derrotados pelo jogador

import java.util.concurrent.atomic.AtomicInteger;

class Counter {
    private int count;
    // o AtomicInteger foi criado para ser usado justamente em casos onde precisamos da contagem de forma atômica
    // com ela nós não vamos precisar do lock, pois ele vai se encarregar de fazer uma comparação e troca os valores
    // baseados se o valor da variável é um valor concreto ou não
    private final AtomicInteger atomicInteger = new AtomicInteger();

    void increment() {
        // essa linha na compilação seria como se tivesse mais de uma linha
        // poderíamos adicionar o synchronized, mas com isso nós perderíamos um pouco de desempenho,
        // pois só podemos ter uma thread acessando aquela instrução naquele momento
        count++;

        // com isso, nós temos certeza de que os valores não serão alterados
        atomicInteger.incrementAndGet();
    }

    public int getCount() {
        return count;
    }

    public AtomicInteger getAtomicInteger() {
        return atomicInteger;
    }
}

public class AtomicIntegerTest01 {
    public static void main(String[] args) throws InterruptedException {
        Counter counter = new Counter();

        // criamos um Runnable que faz a lógica de contagem (ex: 20.000)
        Runnable r = () -> {
            for (int i = 0; i < 10000; i++) {
                counter.increment();
            }
        };

        Thread t1 = new Thread(r);
        Thread t2 = new Thread(r);
        t1.start();
        t2.start();

        t1.join(); // a thread main vai se juntar primeiro ao t1
        t2.join(); // depois ele vai se juntar a t2

        System.out.println(counter.getCount());
        System.out.println(counter.getAtomicInteger());
    }
}
