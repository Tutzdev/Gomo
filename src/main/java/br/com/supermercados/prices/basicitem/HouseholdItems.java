package br.com.supermercados.prices.basicitem;

import java.util.List;

final class HouseholdItems {

    private static final String AISLE = "Casa e cozinha";

    static final List<BasicItem> ALL = List.of(
        BasicItem.of(
            "papel-toalha",
            "Papel-toalha",
            AISLE,
            Measure.UN,
            "2",
            "^(?:PAPEL TOALHA|TOALHA (?:DE )?PAPEL|PAPEL TOA|TOALHA PAP)\\b|^TOALHA (?:SNOB|KITCHEN|SCALA"
                    + "|COQUETEL|SCOTT|STYLUS|YURI|ABSOLUTO|MILI|SULLEG|CHEFF|MIRAFIORI)\\b",
            "INTERFOLHA[A-Z]*|INTERF|BANHO|ROSTO|MESA|200 FOLHAS|UMEDECIDA|REUTILIZAVEL|PORTA|SUPORTE|1000|BOBINA"
                    + "|MAXI ROLO|GIGANTE|[2-9]00|TRIPLA|1 ROLO|LENCO|BABY|F TRIPLA|LAVAVEL|MEGA|120"
                    + "|LV[0-9]{3}[A-Z0-9]*|550FL")
            .alsoKnownAs("papel toalha", "toalha de papel"),
        BasicItem.of(
            "guardanapo",
            "Guardanapo de papel",
            AISLE,
            Measure.UN,
            "50",
            "^(?:GUARDANAPOS?|GUARD|GUARDAN)\\b",
            "DECORADO|FOLHA DUPLA|DUPLA|33X33|33 X 33|30X30|30 X 30|32X32|TECIDO|FESTA|PORTA|COQUETEL|COLORIDO|FD"
                    + "|LINHO|NATAL|NATALINO|SUPORTE|F DUPLA|BORDADO|ALGODAO|32 5|32 7|33 5|40X40|HAPPY|ESTAMPADO"
                    + "|TRIPLA|29X29|ROUPA|30 5|39")
            .alsoKnownAs("guardanapos"),
        BasicItem.of(
            "papel-aluminio",
            "Papel-alumínio",
            AISLE,
            Measure.M,
            "7.5",
            "^PAPEL (?:DE )?(?:ALUMINIO|ALUM|ALUMIN)\\b|^(?:ALUMINIO|ROLO (?:DE )?ALUMINIO"
                    + "|FOLHA (?:DE )?ALUMINIO)\\b",
            "FORMA|BANDEJA|MARMITEX|ASSADEIRA|PANELA|LIMPA|45CM|45X|45 X|MARMITA|BRILHO|CARTAO|100M|65M"
                    + "|45X[0-9]+[A-Z]*|FOGAO")
            .alsoKnownAs("papel alumínio", "papel laminado"),
        BasicItem.of(
            "filme-pvc",
            "Filme de PVC",
            AISLE,
            Measure.M,
            "30",
            "^(?:FILME|FILM|ROLO (?:DE )?FILME|ROLOPAC|PAPEL FILME)\\b(?=.*\\b(?:PVC|PLASTICO|PL|TRANSPARENTE"
                    + "|WYDA|BOREDA|ROLOPAC|ALIMENTOS?|THEOTO|LUSAFILM|DOVER|ESTRELA|PLAST)\\b)",
            "STRETCH|CAMERA|DVD|100M|300M|INSULFILM|POLAROID|300 M|SOLAR|INSTAX|FOTOGRAFICO|CHURRASCO|ASSADOS")
            .alsoKnownAs("papel filme", "plástico filme"),
        BasicItem.of(
            "papel-manteiga",
            "Papel-manteiga",
            AISLE,
            Measure.M,
            "7.5",
            "^PAPEL (?:MANTEIGA|MANT)\\b",
            "FORMA|FOLHAS|AIR|FRYER|AIRFRYER|REDONDO|DISCO|CAPA|50M|CUPCAKE|FORMINHA")
            .alsoKnownAs("papel manteiga"),
        BasicItem.of(
            "filtro-de-cafe-103",
            "Filtro de papel para café nº 103",
            AISLE,
            Measure.UN,
            "30",
            "^(?:FILTRO|COADOR|FILT)\\b(?=.*\\b(?:CAFE|PAPEL|MELITTA|PILAO|3 CORACOES|JOVITA|BRIGITTA|CORACOES"
                    + "|UNIAO|MARATA|MELLITA|ITAMARATY|PAP|3CORACOES)\\b)(?=.*\\b(?:103|N 103|N103|NR 103)\\b)",
            "SUPORTE|PORTA|TECIDO|PANO|NYLON|GARRAFA|JARRA|REUTILIZAVEL|LONGA|PERMANENTE|INJETEMP|CEREJEIRA|LILIKA")
            .alsoKnownAs("coador de café", "filtro de café", "filtro melitta"),
        BasicItem.of(
            "filtro-de-cafe-102",
            "Filtro de papel para café nº 102",
            AISLE,
            Measure.UN,
            "30",
            "^(?:FILTRO|COADOR|FILT)\\b(?=.*\\b(?:CAFE|PAPEL|MELITTA|PILAO|3 CORACOES|JOVITA|BRIGITTA|CORACOES"
                    + "|UNIAO|MARATA|MELLITA|ITAMARATY|PAP|3CORACOES)\\b)(?=.*\\b(?:102|N 102|N102|NR 102)\\b)",
            "SUPORTE|PORTA|TECIDO|PANO|NYLON|GARRAFA|JARRA|REUTILIZAVEL|LONGA|PERMANENTE|INJETEMP|CEREJEIRA|LILIKA")
            .alsoKnownAs("coador de café", "filtro de café"),
        BasicItem.of(
            "vela-comum",
            "Vela comum branca",
            AISLE,
            Measure.UN,
            "8",
            "^VELAS?\\b(?=.*\\b(?:N ?[3568]|NUMERO|COMUM|N 3|N 5|N 6|N 8|BRANCA|LISA|LIDER|SANTA LUZIA|PALITO)\\b)",
            "ANIVERSARIO|ANIV|AROMATICA|AROM|DIAS|7 DIAS|DECORATIVA|RECHAUD|CITRONELA|MUSICAL|NUM|FAISCA"
                    + "|ELETRONICA|LED|VOTIVA|CERA|PERFUMADA|CASTICAL|BOLO|ESTRELA|GLITTER|METALIZADA|VULCAO|DIA"
                    + "|AMARELA|VERMELHA|PRETA|CORES|AZUL|ROSA|FILTRO|FESTCOLOR|7D|21|FESTA|GLITER|NUMERAD[AO]"
                    + "|NUMEROS|JUNCO|LATEX|ART|BIG|BASIC|LIVE|PAVIO|LUMIERE")
            .alsoKnownAs("vela", "vela para falta de luz"),
        BasicItem.of(
            "carvao",
            "Carvão para churrasco",
            AISLE,
            Measure.KG,
            "3",
            "^CARVAO\\b",
            "ATIVADO|COCO|BRIQUETE|DESENHO|CAPSULAS?|SABONETE|DENTAL|ECOLOGICO|NARGUILE|CREME|ACENDEDOR")
            .alsoKnownAs("carvão vegetal", "carvão"),
        BasicItem.of(
            "acendedor",
            "Acendedor de churrasqueira",
            AISLE,
            Measure.KG,
            "0.4",
            "^(?:ACENDEDOR|ALCOOL GEL ACENDEDOR|ALCOOL GEL (?:PARA |P )?CHURRASQUEIRA)\\b(?=.*\\b(?:GEL"
                    + "|[0-9]+(?:G|GR))\\b)",
            "FOGAO|ISQUEIRO|ELETRICO|TIPO PISTOLA|TABLETE|PASTILHA|CUBOS|MAGICLICK|LONGO|USUAL|AUTOMATICO"
                    + "|PASTILHAS|SOLIDO")
            .alsoKnownAs("acendedor de carvão"),
        BasicItem.of(
            "pilha-aa",
            "Pilha alcalina AA",
            AISLE,
            Measure.UN,
            "2",
            "^PILHAS?\\b(?=.*\\b(?:ALCALINA|ALC|ALCAL|ALCALINAS)\\b)(?=.*\\b(?:AA|PEQUENA|PEQ)\\b)",
            "AAA|PALITO|RECARREGAVEL|ZINCO|9V|LITHIUM|MEDIA|GRANDE|BATERIA|AUDITIV[AO]")
            .alsoKnownAs("pilha", "pilha pequena"),
        BasicItem.of(
            "pilha-aaa",
            "Pilha alcalina AAA (palito)",
            AISLE,
            Measure.UN,
            "2",
            "^PILHAS?\\b(?=.*\\b(?:ALCALINA|ALC|ALCAL|ALCALINAS)\\b)(?=.*\\b(?:AAA|PALITO|PAL|3A)\\b)",
            "RECARREGAVEL|ZINCO|9V|LITHIUM|MEDIA|GRANDE|BATERIA|AUDITIV[AO]")
            .alsoKnownAs("pilha", "pilha palito"),
        BasicItem.of(
            "lampada-led-9w",
            "Lâmpada LED 9 W",
            AISLE,
            Measure.UN,
            "1",
            "^(?:LAMPADA|LAMP)\\b(?=.*\\bLED\\b)(?=.*\\b(?:9W|9 W|09W|9 5W|8 5W|09 W|8W|10W)\\b)",
            "TUBULAR|DICROICA|SPOT|PLAFON|INTELIGENTE|SMART|COLORIDA|RGB|BATERIA|EMERGENCIA|FILAMENTO|VELA|WIFI"
                    + "|PAINEL|KIT|PAR|BULBO 3|LUMINARIA|AR111|GU10|VINTAGE|AUTOMOTIVA|C 2|C 3")
            .alsoKnownAs("lâmpada", "lâmpada de led")
            .soldByThePiece(),
        BasicItem.of(
            "copo-descartavel-200",
            "Copo descartável 200 ml",
            AISLE,
            Measure.UN,
            "100",
            "^COPOS?\\b(?=.*\\b(?:DESCARTAVEL|DESC|PLASTICO|PLAST|DESCARTAVEIS|DESCART|TRANSPARENTE|COPOBRAS"
                    + "|ULTRA|TOTALPLAST|COPOSUL)\\b)(?=.*\\b(?:200ML|200|180ML|180)\\b)",
            "TAMPA|PAPEL|ISOPOR|ACRILICO|TERMICO|VIDRO|REUTILIZAVEL|ECO|CRISTAL|BIODEG[A-Z]*|TERM|CANUDO|LISO"
                    + "|DRINK|FESTA|COLORIDO|NEON|NADIR|INFANTIL|VERMELHO")
            .alsoKnownAs("copo plástico", "copo descartável"),
        BasicItem.of(
            "palito-de-dente",
            "Palito de dente",
            AISLE,
            Measure.UN,
            "100",
            "^PALITOS?\\b(?=.*\\b(?:DENTE|DENTAL|ROLICO|GINA|THEOTO|DENTES|FIAT|PARANA|ROL|BAMBU 100|ESTILO)\\b)",
            "CHURRASCO|SORVETE|PICOLE|FOSFORO|UNHA|QUEIJO|CHOC[A-Z]*|BISC[A-Z]*|SALG[A-Z]*|HASHI|MENTOLADO|FIO"
                    + "|ESPETO|PETISCO|CAO|CAES|FLEX|COQUETEL|MASCAR|PETISCOS|KOMATI")
            .alsoKnownAs("palito gina", "paliteiro"));

    private HouseholdItems() {}
}
