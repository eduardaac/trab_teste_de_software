package br.edu.ufjf.dcc168.jogo_aquario;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * TestSet-Mut: casos de teste adicionados na Parte III a partir da análise dos
 * mutantes que permaneceram vivos no PITest (todos os operadores, ALL).
 */
public class TestSetMut {
    private static final String NL = System.lineSeparator();

    private static String mensagem(Runnable acao) {
        return assertThrows(IllegalArgumentException.class, acao::run).getMessage();
    }

    private static String linhas(String... linhas) {
        StringBuilder sb = new StringBuilder();
        for (String linha : linhas)
            sb.append(linha).append(NL);
        return sb.toString();
    }

    // ---------------------------------------------------------------- validação

    @Test
    @DisplayName("CTM01 - N, MA, RB e MB não positivos são rejeitados com mensagem completa")
    public void ctm01ValidacaoDosDemaisParametros() {
        Random r = new Random(Cenario.SEMENTE);

        assertEquals("N deve ser um inteiro positivo (informado: 0).", mensagem(() -> new Aquario(2, 0, 1, 1, 1, 1, r)));
        assertEquals("MA deve ser um inteiro positivo (informado: 0).", mensagem(() -> new Aquario(2, 2, 1, 0, 1, 1, r)));
        assertEquals("RB deve ser um inteiro positivo (informado: -1).", mensagem(() -> new Aquario(2, 2, 1, 1, -1, 1, r)));
        assertEquals("MB deve ser um inteiro positivo (informado: 0).", mensagem(() -> new Aquario(2, 2, 1, 1, 1, 0, r)));
    }

    @Test
    @DisplayName("CTM02 - X = 0 e Y = 0 são rejeitados (X e Y devem ser positivos)")
    public void ctm02ValidacaoDeXeY() {
        Random r = new Random(Cenario.SEMENTE);

        assertEquals("X deve ser um inteiro positivo (informado: 0).",
                mensagem(() -> new Aquario(3, 3, 0, 1, 1, 1, 1, 1, r)));
        assertEquals("Y deve ser um inteiro positivo (informado: 0).",
                mensagem(() -> new Aquario(3, 3, 1, 0, 1, 1, 1, 1, r)));
    }

    @Test
    @DisplayName("CTM03 - Gerador aleatório nulo é rejeitado")
    public void ctm03RandomNulo() {
        assertThrows(NullPointerException.class, () -> new Aquario(2, 2, 1, 1, 1, 1, null));
    }

    // ---------------------------------------------------------------- vizinhança

    @Test
    @DisplayName("CTM04 - Peixe A move-se para a célula livre abaixo (vizinho di = +1)")
    public void ctm04MovimentoParaBaixo() {
        Aquario aquario = Cenario.montar(5, 5, 5, 5, "A", ".");
        IPeixe peixe = aquario.getPeixe(0, 0);

        aquario.iterar();

        assertNull(aquario.getPeixe(0, 0));
        assertSame(peixe, aquario.getPeixe(1, 0));
    }

    @Test
    @DisplayName("CTM05 - Peixe A move-se para a célula livre acima (vizinho di = -1)")
    public void ctm05MovimentoParaCima() {
        Aquario aquario = Cenario.montar(5, 5, 5, 5, ".", "A");
        IPeixe peixe = aquario.getPeixe(1, 0);

        aquario.iterar();

        assertSame(peixe, aquario.getPeixe(0, 0));
        assertNull(aquario.getPeixe(1, 0));
    }

    @Test
    @DisplayName("CTM06 - Peixe A move-se para a célula livre à esquerda (vizinho dj = -1)")
    public void ctm06MovimentoParaEsquerda() {
        Aquario aquario = Cenario.montar(5, 5, 5, 5, ".A");
        IPeixe peixe = aquario.getPeixe(0, 1);

        aquario.iterar();

        assertSame(peixe, aquario.getPeixe(0, 0));
        assertNull(aquario.getPeixe(0, 1));
    }

    @Test
    @DisplayName("CTM07 - Vizinhos são percorridos linha a linha: a 1ª opção é a do noroeste e a última a do sudeste")
    public void ctm07OrdemDosVizinhosEEscolha() {
        Aquario primeira = Cenario.montarCom(new Cenario.RandomFixo(Cenario.RandomFixo.PRIMEIRA), 5, 5, 5, 5,
                "...", ".A.", "...");
        IPeixe a1 = primeira.getPeixe(1, 1);
        primeira.iterar();
        assertSame(a1, primeira.getPeixe(0, 0));

        Aquario ultima = Cenario.montarCom(new Cenario.RandomFixo(Cenario.RandomFixo.ULTIMA), 5, 5, 5, 5,
                "...", ".A.", "...");
        IPeixe a2 = ultima.getPeixe(1, 1);
        ultima.iterar();
        assertSame(a2, ultima.getPeixe(2, 2));
    }

    @Test
    @DisplayName("CTM08 - Posições iniciais variam com a semente (distribuição aleatória)")
    public void ctm08DistribuicaoInicialAleatoria() {
        Set<String> disposicoes = new HashSet<>();
        for (long semente = 0; semente < 20; semente++)
            disposicoes.add(new Aquario(1, 3, 1, 1, 1, 1, 1, 1, new Random(semente)).toString());

        assertTrue(disposicoes.size() > 1, "todas as sementes geraram a mesma disposição: " + disposicoes);
    }

    // ---------------------------------------------------------------- estado dos peixes

    @Test
    @DisplayName("CTM09 - Peixe A criado com iterações paradas = MA-1 morre na próxima iteração sem espaço")
    public void ctm09PeixeAComContadorDeParadoInicial() {
        Aquario aquario = Cenario.montar(5, 3, 5, 5, ".");
        PeixeA peixe = new PeixeA(0, 2);
        aquario.posicionarPeixe(0, 0, peixe);

        assertEquals(2, peixe.getIteracoesParado());
        aquario.iterar();
        assertNull(aquario.getPeixe(0, 0));
    }

    @Test
    @DisplayName("CTM10 - Movimento de A zera o contador de iterações paradas")
    public void ctm10MovimentoZeraContadorDeParado() {
        Aquario aquario = Cenario.montar(5, 3, 5, 5, "..");
        PeixeA peixe = new PeixeA(0, 2);
        aquario.posicionarPeixe(0, 0, peixe);

        aquario.iterar();

        assertSame(peixe, aquario.getPeixe(0, 1));
        assertEquals(0, peixe.getIteracoesParado());
        assertEquals(1, peixe.getMovimentosSeguidos());
    }

    @Test
    @DisplayName("CTM11 - Peixe B recém-criado não comeu nenhum A: com RB = 1 move-se em vez de reproduzir")
    public void ctm11PeixeBNovoNaoReproduz() {
        Aquario aquario = Cenario.montar(5, 5, 1, 5, "B.");
        PeixeB peixe = (PeixeB) aquario.getPeixe(0, 0);

        assertEquals(0, peixe.getPeixesComidos());
        assertEquals(0, peixe.getIteracoesSemComer());
        aquario.iterar();

        assertEquals(1, aquario.contarPeixes(Tipo.B));
        assertSame(peixe, aquario.getPeixe(0, 1));
    }

    @Test
    @DisplayName("CTM12 - Peixe B criado com jejum = MB-1 morre de fome na próxima iteração")
    public void ctm12PeixeBComJejumInicial() {
        Aquario aquario = Cenario.montar(5, 5, 5, 3, "..");
        PeixeB peixe = new PeixeB(0, 2);
        aquario.posicionarPeixe(0, 0, peixe);

        assertEquals(2, peixe.getIteracoesSemComer());
        aquario.iterar();
        assertEquals(0, aquario.contarPeixes(Tipo.B));
    }

    // ---------------------------------------------------------------- saída na tela

    @Test
    @DisplayName("CTM13 - toString mostra a matriz completa, com espaços entre colunas e uma linha por linha")
    public void ctm13RepresentacaoDaMatriz() {
        Aquario aquario = Cenario.montar(5, 5, 5, 5, "A.B", ".BA");

        assertEquals(linhas("A . B", ". B A"), aquario.toString());
    }

    @Test
    @DisplayName("CTM14 - Saída de uma iteração: cabeçalho, matriz e contagem de peixes")
    public void ctm14SaidaDeUmaIteracao() {
        Aquario aquario = Cenario.montarCom(new Cenario.RandomFixo(Cenario.RandomFixo.PRIMEIRA), 5, 5, 5, 5,
                "A..", "...", "..B");
        Cenario.Saida out = new Cenario.Saida();
        Game game = new Game(aquario, Cenario.entrada(""), out.stream);

        game.executarIteracao();
        game.executarIteracao();

        assertEquals(2, game.getPontuacao());
        String esperado = linhas("Iteração 1:", ". A .", ". B .", ". . .", "Peixes A: 1 | Peixes B: 1");
        assertTrue(out.texto().startsWith(esperado), out.texto());
    }

    @Test
    @DisplayName("CTM15 - jogar() mostra o estado inicial e a pergunta de continuação")
    public void ctm15EstadoInicialEPergunta() {
        Cenario.Saida out = new Cenario.Saida();
        Game game = new Game(Cenario.montar(5, 5, 5, 10, "B"), Cenario.entrada("n\n"), out.stream);

        assertEquals(1, game.jogar());

        assertTrue(out.texto().startsWith(linhas("Estado inicial:", "B", "Iteração 1:")), out.texto());
        assertTrue(out.texto().contains("Continuar? (s/n): Fim de jogo: encerrado pelo jogador."), out.texto());
        assertFalse(out.texto().contains("Opção inválida"), out.texto());
    }

    @Test
    @DisplayName("CTM16 - Respostas com espaços e em maiúsculas são aceitas sem mensagem de erro")
    public void ctm16RespostaComEspacos() {
        Cenario.Saida out = new Cenario.Saida();
        Game game = new Game(Cenario.montar(5, 5, 5, 10, "B"), Cenario.entrada("  s  \n N \n"), out.stream);

        assertEquals(2, game.jogar());
        assertFalse(out.texto().contains("Opção inválida"), out.texto());
    }

    // ---------------------------------------------------------------- parâmetros

    @Test
    @DisplayName("CTM17 - Cada parâmetro é repassado à posição correta do aquário (M N X Y RA MA RB MB)")
    public void ctm17MapeamentoDosParametros() {
        Aquario aquario = Main.criarAquario(new int[] { 3, 4, 1, 2, 5, 6, 7, 8 }, new Random(Cenario.SEMENTE));

        assertEquals(3, aquario.getLinhas());
        assertEquals(4, aquario.getColunas());
        assertEquals(1, aquario.contarPeixes(Tipo.A));
        assertEquals(2, aquario.contarPeixes(Tipo.B));
        assertEquals(5, aquario.getReproducaoA());
        assertEquals(6, aquario.getMortalidadeA());
        assertEquals(7, aquario.getReproducaoB());
        assertEquals(8, aquario.getMortalidadeB());
    }

    @Test
    @DisplayName("CTM18 - Mensagens de erro de conversão são completas")
    public void ctm18MensagensDeConversao() {
        assertEquals("São esperados 8 parâmetros: M N X Y RA MA RB MB.",
                mensagem(() -> Parametros.converter(new String[] { "1" })));
        assertEquals("MA deve ser um número inteiro (informado: dois).",
                mensagem(() -> Parametros.converterInteiro("MA", "dois")));
    }

    @Test
    @DisplayName("CTM19 - Espaços em volta de um número são ignorados na conversão")
    public void ctm19ConversaoIgnoraEspacos() {
        assertEquals(3, Parametros.converterInteiro("M", "  3 "));
    }
}
