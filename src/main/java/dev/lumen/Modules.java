package dev.lumen;

import dev.lumen.Module.Category;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Modules {
    private static final Map<String, Module> ALL = new LinkedHashMap<>();

    private static Module add(String id, String name, String desc, Category cat) {
        Module m = new Module(id, name, desc, cat);
        ALL.put(id, m);
        return m;
    }

    private static void hud(String id, String name, String desc, double x, double y) {
        Module m = add(id, name, desc, Category.HUD);
        m.x = x;
        m.y = y;
    }

    static {
        hud("watermark", "Marca d'água", "Nome do client", 0.01, 0.01);
        hud("fps", "FPS", "Quadros por segundo", 0.01, 0.07);
        hud("ping", "Ping", "Latência do servidor", 0.01, 0.13);
        hud("coords", "Coordenadas", "Posição X Y Z", 0.01, 0.19);
        hud("direction", "Direção", "Para onde você olha", 0.01, 0.25);
        hud("biome", "Bioma", "Bioma atual", 0.01, 0.31);
        hud("speed", "Velocidade", "Blocos por segundo", 0.01, 0.37);
        hud("light", "Luz", "Nível de luz no bloco", 0.01, 0.43);
        hud("day", "Dia", "Contador de dias", 0.01, 0.49);
        hud("clock", "Relógio", "Hora real", 0.90, 0.01);
        hud("session", "Sessão", "Tempo jogando", 0.90, 0.07);
        hud("memory", "Memória", "RAM usada", 0.90, 0.13);
        hud("server", "Servidor", "Endereço atual", 0.80, 0.19);
        hud("cps", "CPS", "Cliques por segundo", 0.01, 0.55);
        hud("keys", "Teclas", "WASD, mouse e espaço", 0.01, 0.70);
        hud("armor", "Armadura", "Peças e durabilidade", 0.62, 0.88);
        hud("held", "Item na mão", "Durabilidade do item", 0.28, 0.90);
        hud("effects", "Poções", "Efeitos ativos", 0.82, 0.40);
        hud("modlist", "Lista de módulos", "Módulos ligados", 0.86, 0.60);

        add("time", "Mudar horário", "Escolhe a hora do dia", Category.WORLD).with("Hora", 18000, 0, 23000, 500);
        add("weather", "Mudar clima", "Chuva ou sol só para você", Category.WORLD)
                .with("Chuva", 1, 0, 1, 0.1).with("Trovão", 0, 0, 1, 0.1);
        add("sky", "Cor do céu", "Céu na cor do tema", Category.WORLD).with("Força", 0.8, 0.1, 1, 0.05);
        add("clouds", "Cor das nuvens", "Nuvens na cor do tema", Category.WORLD);
        add("mist", "Névoa", "Neblina colorida", Category.WORLD).with("Distância", 64, 16, 192, 8);
        add("fireflies", "Vagalumes", "Luzes piscando ao redor", Category.WORLD)
                .with("Quantidade", 40, 5, 150, 5).with("Raio", 10, 4, 24, 1);
        add("snow", "Neve mágica", "Flocos caindo", Category.WORLD).with("Quantidade", 4, 1, 20, 1);
        add("cherry", "Pétalas", "Folhas de cerejeira", Category.WORLD).with("Quantidade", 2, 1, 12, 1);
        add("sparkles", "Brilhos", "Pontos de luz no ar", Category.WORLD).with("Quantidade", 2, 1, 12, 1);
        add("portal", "Poeira do End", "Partículas roxas", Category.WORLD).with("Quantidade", 4, 1, 20, 1);

        add("wings", "Asas", "Asas de luz", Category.PLAYER).with("Tamanho", 1, 0.5, 2, 0.1).with("Batida", 1, 0, 3, 0.1);
        add("halo", "Auréola", "Anel sobre a cabeça", Category.PLAYER).with("Raio", 0.35, 0.2, 0.7, 0.05);
        add("hat", "Chapéu cônico", "Cone colorido", Category.PLAYER).with("Raio", 0.6, 0.3, 1, 0.05);
        add("orbit", "Órbita", "Esferas girando", Category.PLAYER).with("Quantidade", 3, 1, 10, 1);
        add("ring", "Anel no chão", "Círculo sob os pés", Category.PLAYER).with("Raio", 0.8, 0.4, 2, 0.1);
        add("shockwave", "Onda de pulo", "Ondas ao pular", Category.PLAYER).with("Tamanho", 2, 1, 5, 0.5);
        add("trail", "Rastro", "Poeira colorida ao andar", Category.PLAYER);
        add("flames", "Rastro de almas", "Chamas azuis ao andar", Category.PLAYER);
        add("hearts", "Corações", "Corações subindo", Category.PLAYER);
        add("notes", "Notas musicais", "Notas ao redor", Category.PLAYER);
        add("hitfx", "Efeito de acerto", "Faíscas ao bater", Category.PLAYER).with("Quantidade", 12, 4, 40, 2);

        add("puddles", "Poças", "Poças com reflexo", Category.WORLD)
                .with("Quantidade", 0.5, 0.2, 0.8, 0.05).with("Reflexo", 0.8, 0.2, 1, 0.05);
        add("rain", "Chuva shader", "Chuva desenhada por shader", Category.WORLD).with("Força", 0.6, 0.1, 1, 0.05);
        add("cyber", "Cyber", "Linhas de circuito no chão", Category.WORLD).with("Raio", 8, 4, 14, 1);
        add("chams", "Chams", "Jogadores coloridos", Category.PLAYER).with("Em você", 1, 0, 1, 1);

        add("crown", "Coroa", "Coroa na cabeça", Category.MODELS);
        add("ears", "Orelhas de gato", "Na cor do tema", Category.MODELS);
        add("horns", "Chifres", "Chifres de demônio", Category.MODELS);
        add("sword", "Espada nas costas", "Espada na diagonal", Category.MODELS);
        add("backpack", "Mochila", "Mochila nas costas", Category.MODELS);
        add("tail", "Cauda", "Cauda que balança", Category.MODELS);
        add("pet", "Mascote", "Bichinho flutuante", Category.MODELS);

        add("fogblur", "Fog Blur", "Desfoque de distância", Category.RENDER)
                .with("Força", 1, 0.25, 3, 0.25).with("Distância", 24, 8, 96, 4);
        add("glasshands", "Glass Hands", "Mãos de vidro fosco", Category.RENDER).with("Opacidade", 0.45, 0.15, 0.9, 0.05);
        add("fullbright", "Brilho total", "Enxergar no escuro", Category.RENDER);
        add("zoom", "Zoom", "Segure C", Category.RENDER).with("Força", 4, 1.5, 10, 0.5);
        add("nohurt", "Sem tremor de dano", "Câmera não balança", Category.RENDER);
        add("lowfire", "Fogo baixo", "Libera a visão em chamas", Category.RENDER).with("Altura", 0.35, 0.1, 0.6, 0.05);
        add("viewmodel", "Posição das mãos", "Move e redimensiona", Category.RENDER)
                .with("X", 0, -1, 1, 0.05).with("Y", 0, -1, 1, 0.05).with("Z", 0, -1, 1, 0.05).with("Escala", 1, 0.4, 1.6, 0.05);
        add("swing", "Velocidade do golpe", "Animação da mão", Category.RENDER).with("Duração", 10, 4, 24, 1);
        add("outline", "Contorno do bloco", "Na cor do tema", Category.RENDER);
        add("crosshair", "Mira customizada", "Cruz na cor do tema", Category.RENDER)
                .with("Tamanho", 5, 1, 12, 1).with("Espaço", 2, 0, 8, 1).with("Espessura", 1, 1, 4, 1).with("Ponto", 0, 0, 1, 1);
        add("tint", "Filtro de cor", "Tom na tela", Category.RENDER).with("Força", 0.1, 0.02, 0.4, 0.02);
        add("bars", "Barras de cinema", "Faixas pretas", Category.RENDER).with("Altura", 0.1, 0.03, 0.2, 0.01);
    }

    public static Module get(String id) { return ALL.get(id); }

    public static boolean on(String id) { return ALL.get(id).enabled; }

    public static double value(String id, String setting) { return ALL.get(id).get(setting); }

    public static List<Module> all() { return new ArrayList<>(ALL.values()); }
}
