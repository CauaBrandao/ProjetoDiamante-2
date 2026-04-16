import java.util.*;
import java.util.stream.*;

public class Brasileirao {

    static class Time {
        String nome;
        int pontos = 0;
        int vitorias = 0;
        int empates = 0;
        int derrotas = 0;
        int golsPro = 0;
        int golsContra = 0;

        public Time(String nome) {
            this.nome = nome;
        }

        int saldoGols() {
            return golsPro - golsContra;
        }

        String categoria() {
            int pts = pontos;

            switch (pts / 4) {
                case 5:
                    return "LÍDER";
                case 4:
                case 3:
                    return pts >= 14 ? "G4" : "MEIO DE TABELA";
                case 2:
                    return "MEIO DE TABELA";
                case 1:
                    return "ALERTA";
                default:
                    return "REBAIXAMENTO";
            }
        }
    }

    static String[] parsearPartida(String linha) {
        String[] partes = linha.split(":");

        if (partes.length != 4) {
            System.out.println("[ERRO] Linha inválida: " + linha);
            return null;
        }

        for (int i = 0; i < partes.length; i++) {
            partes[i] = partes[i].trim().toUpperCase();
        }

        return partes;
    }

    public static void main(String[] args) {

        String[] partidas = {
                "Flamengo:3:1:Palmeiras",
                "Corinthians:0:0:São Paulo",
                "Atletico-MG:2:2:Fluminense",
                "Palmeiras:1:0:Corinthians",
                "São Paulo:3:2:Flamengo",
                "Fluminense:0:1:Atletico-MG",
                "Flamengo:2:0:Corinthians",
                "Palmeiras:4:1:Fluminense",
                "São Paulo:0:0:Atletico-MG",
                "Corinthians:1:3:Fluminense",
                "Atletico-MG:0:2:Flamengo",
                "Fluminense:1:1:São Paulo"
        };

        Map<String, Time> tabela = new HashMap<>();
        List<Integer> golsPartidas = new ArrayList<>();

        for (int i = 0; i < partidas.length; i++) {

            String[] dados = parsearPartida(partidas[i]);
            if (dados == null) continue;

            String casa = dados;
            int golsCasa = Integer.parseInt(dados);
            int golsFora = Integer.parseInt(dados);
            String fora = dados;

            tabela.putIfAbsent(casa, new Time(casa));
            tabela.putIfAbsent(fora, new Time(fora));

            Time tCasa = tabela.get(casa);
            Time tFora = tabela.get(fora);

            tCasa.golsPro += golsCasa;
            tCasa.golsContra += golsFora;

            tFora.golsPro += golsFora;
            tFora.golsContra += golsCasa;

            golsPartidas.add(golsCasa + golsFora);

            if (golsCasa > golsFora) {
                tCasa.pontos += 3;
                tCasa.vitorias++;
                tFora.derrotas++;
            } else if (golsCasa < golsFora) {
                tFora.pontos += 3;
                tFora.vitorias++;
                tCasa.derrotas++;
            } else {
                tCasa.pontos += 1;
                tFora.pontos += 1;
                tCasa.empates++;
                tFora.empates++;
            }
        }

        int contador = 0;
        while (contador < 1) {
            System.out.println("\nProcessamento concluído!");
            contador++;
        }

        Time artilheiro = tabela.values().stream()
                .max(Comparator.comparingInt(t -> t.golsPro))
                .orElse(null);

        System.out.println("\nTime com mais gols: " + artilheiro.nome);

        double media = golsPartidas.stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0);

        System.out.println("Média de gols por partida: " + String.format("%.2f", media));

        List<Time> rebaixados = tabela.values().stream()
                .filter(t -> t.pontos < 4)
                .collect(Collectors.toList());

        System.out.println("Zona de rebaixamento:");
        rebaixados.forEach(t -> System.out.println(t.nome));

        List<Time> classificados = tabela.values().stream()
                .sorted(Comparator.comparingInt((Time t) -> t.pontos).reversed())
                .collect(Collectors.toList());

        System.out.println("\n=== CAMPEONATO BRASILEIRO 2026 ===");
        System.out.println("POS | TIME         | PTS | V | E | D | SG | CATEGORIA");
        System.out.println("-----------------------------------------------------");

        int pos = 1;

        for (Time t : classificados) {
            System.out.println(String.format(
                    "%-3d | %-12s | %-3d | %-1d | %-1d | %-1d | %+3d | %s",
                    pos++,
                    t.nome,
                    t.pontos,
                    t.vitorias,
                    t.empates,
                    t.derrotas,
                    t.saldoGols(),
                    t.categoria()
            ));
        }
    }
}
