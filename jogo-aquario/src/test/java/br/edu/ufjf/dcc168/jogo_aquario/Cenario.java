package br.edu.ufjf.dcc168.jogo_aquario;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.util.Scanner;

final class Cenario {
    static final long SEMENTE = 42L;

    private Cenario() {
    }

    static Aquario montar(int ra, int ma, int rb, int mb, String... linhas) {
        return montarCom(new Random(SEMENTE), ra, ma, rb, mb, linhas);
    }

    static Aquario montarCom(Random random, int ra, int ma, int rb, int mb, String... linhas) {
        Aquario aquario = new Aquario(linhas.length, linhas[0].length(), ra, ma, rb, mb, random);
        for (int i = 0; i < linhas.length; i++)
            for (int j = 0; j < linhas[i].length(); j++) {
                char c = linhas[i].charAt(j);
                if (c == 'A')
                    aquario.posicionarPeixe(i, j, new PeixeA());
                else if (c == 'B')
                    aquario.posicionarPeixe(i, j, new PeixeB());
            }
        return aquario;
    }

    static void iterar(Aquario aquario, int vezes) {
        for (int k = 0; k < vezes; k++)
            aquario.iterar();
    }

    /**
     * Gerador "aleatório" controlado: sempre escolhe a primeira opção (PRIMEIRA)
     * ou a última (ULTIMA) entre as células possíveis.
     */
    static final class RandomFixo extends Random {
        private static final long serialVersionUID = 1L;
        static final int PRIMEIRA = 0;
        static final int ULTIMA = -1;
        private final int escolha;

        RandomFixo(int escolha) {
            this.escolha = escolha;
        }

        @Override
        public int nextInt(int limite) {
            return escolha == ULTIMA ? limite - 1 : escolha;
        }
    }

    static Scanner entrada(String texto) {
        return new Scanner(new ByteArrayInputStream(texto.getBytes(StandardCharsets.UTF_8)), "UTF-8");
    }

    static final class Saida {
        private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        final PrintStream stream = new PrintStream(buffer, true);

        String texto() {
            return buffer.toString();
        }
    }
}
