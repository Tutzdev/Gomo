package br.com.supermercados.prices.basicitem;

import java.util.List;

final class SweetItems {

    private static final String AISLE = "Biscoitos e doces";

    static final List<BasicItem> ALL = List.of(
        BasicItem.of(
            "biscoito-cream-cracker",
            "Biscoito cream cracker",
            AISLE,
            Measure.KG,
            "0.35",
            "^(?:BISCOITO|BISC|BIS|BOLACHA)\\b(?=.*\\b(?:CREAM ?CRACKER|CRACKER|CREAM CRAC[A-Z]*|CRACK|CR CRACKER"
                    + "|C CRACKER)\\b)",
            "INTEGRAL|INTEG|INT|GERGELIM|GERG|AGUA|GRAOS|CLUB|SOCIAL|QUEIJO|MANTEIGA|AMANTEIGADO|GLUTEN|LIGHT"
                    + "|FIBRAS|CEBOLA|MINI|LEITE|CEREAIS|PIZZA|ALHO|AVEIA|MULTIGRAOS|ARROZ|PRESUNTO|OREGANO|AZEITE"
                    + "|CALDO|FRANGO|LINHACA|CHIA|TOMATE|RECH[A-Z]*|SKINNY|SNACK|EQLIBRI|GOLDFISH|RICE|TRIBOS|LIMAO"
                    + "|MUSS|CROCKS|TUCS?|DUX|CHEDDAR")
            .alsoKnownAs("cream cracker", "bolacha cream cracker", "bolacha salgada"),
        BasicItem.of(
            "biscoito-agua-e-sal",
            "Biscoito água e sal",
            AISLE,
            Measure.KG,
            "0.35",
            "^(?:BISCOITO|BISC|BIS|BOLACHA)\\b(?=.*\\bAGUA\\b)(?=.*\\bSAL\\b)|^(?:BISCOITO"
                    + "|BISC)\\b(?=.*\\bAGUA (?:E )?GERGELIM NAO\\b)",
            "INTEGRAL|INTEG|INT|GERGELIM|GERG|GRAOS|GLUTEN|LIGHT|MINI|CEREAIS|POLVILHO|QUEIJO|RECH[A-Z]*|MANTEIGA"
                    + "|LACTOSE|SCHAR|SNACKERS")
            .alsoKnownAs("bolacha água e sal", "bolacha salgada"),
        BasicItem.of(
            "biscoito-maisena",
            "Biscoito maisena",
            AISLE,
            Measure.KG,
            "0.35",
            "^(?:BISCOITO|BISC|BIS|BOLACHA)\\b(?=.*\\b(?:MAIZENA|MAISENA|MAIZ|MAIZEN)\\b)",
            "CHOCOLATE|CHOC|CHO|INTEGRAL|INTEG|GLUTEN|LACTOSE|LIGHT|ZERO|MINI|RECH[A-Z]*|LEITE|BANANA|COCO|CACAU"
                    + "|CASEIRO|SEQUILHO|LOWCUCAR|VEGANO|NATURAL LIFE")
            .alsoKnownAs("bolacha maizena", "bolacha de maisena"),
        BasicItem.of(
            "biscoito-maria",
            "Biscoito maria",
            AISLE,
            Measure.KG,
            "0.35",
            "^(?:BISCOITO|BISC|BIS|BOLACHA)\\b(?=.*\\bMARIA\\b)",
            "CHOCOLATE|CHOC|INTEGRAL|INTEG|GLUTEN|LACTOSE|LIGHT|ZERO|MINI|RECH[A-Z]*|MAIZENA|MAISENA|MOLE|SANTA"
                    + "|CACAU|DONA|SCHAR|GLUTEM|LOWCUCAR")
            .alsoKnownAs("bolacha maria"),
        BasicItem.of(
            "biscoito-recheado-chocolate",
            "Biscoito recheado de chocolate",
            AISLE,
            Measure.KG,
            "0.13",
            "^(?:BISCOITO|BISC|BIS|BOLACHA)\\b(?=.*\\b(?:RECHEADO|RECH|RECHEADINHO"
                    + "|RECHEIO)\\b)(?=.*\\b(?:CHOCOLATE|CHOC|CHOCOL|CHOCO)\\b)",
            "WAFER|MORANGO|BAUNILHA|LIMAO|ZERO|DIET|INTEGRAL|GLUTEN|COOKIES?|BRANCO|AVELA|MENTA|DUPLO|LEITE|LEIT"
                    + "|MINI|COCO|DOCE|MARSHMALLOW|CARAMELO|AMENDOIM|CHEESECAKE|BOLO|NUTELLA|KINDER|LACTOSE"
                    + "|COBERT[A-Z]*|KIT KAT|OVOMALTINE|MAIS|BAHLSEN|BISCLAND|CHOCOMUU|LOWCUCAR|ROSQUINHA|ROSQ")
            .alsoKnownAs("bolacha recheada", "biscoito recheado"),
        BasicItem.of(
            "biscoito-recheado-morango",
            "Biscoito recheado de morango",
            AISLE,
            Measure.KG,
            "0.13",
            "^(?:BISCOITO|BISC|BIS|BOLACHA)\\b(?=.*\\b(?:RECHEADO|RECH|RECHEADINHO|RECHEIO)\\b)(?=.*\\b(?:MORANGO"
                    + "|MOR|MORANG)\\b)",
            "WAFER|CHOCOLATE BRANCO|CHOC|CHOCOLATE|ZERO|DIET|INTEGRAL|GLUTEN|COOKIES?|MINI|CHEESECAKE|LACTOSE"
                    + "|COBERT[A-Z]*|BOLO|CANINA|LOWCUCAR|TUB|CHAMBINHO|ROSQUINHA|ROSQ")
            .alsoKnownAs("bolacha recheada", "biscoito recheado"),
        BasicItem.of(
            "biscoito-wafer",
            "Biscoito wafer",
            AISLE,
            Measure.KG,
            "0.1",
            "^(?:(?:BISCOITO|BISC|BIS|BOLACHA) )?(?:WAFER|WAFFER)\\b|^(?:BISCOITO|BISC|BIS"
                    + "|BOLACHA)\\b(?: [A-Z]+){1,2} (?:WAFER|WAFFER)\\b",
            "COBERT[A-Z]*|COB|ZERO|DIET|INTEGRAL|GLUTEN|LACTOSE|AVELA|KIT KAT|BIS|MINI|PALITO|CANUDO|LINEA|BOLO"
                    + "|SORVETE|LOACKER|ROLL|ROLLS|STICK|PALITOS|CHOC LACTA|LINDT|TUBETES?|TORTA|PISTACHE|VEG[A-Z]*"
                    + "|LOWCUCAR|PROTEIN[A-Z]*|MILKA|NUTELLA|KINDER|BALL|NAKED|PRO|TRENTO|DADINHO|BISCOLATA|KITKAT"
                    + "|WHEYFER|WHEY")
            .alsoKnownAs("bolacha wafer"),
        BasicItem.of(
            "biscoito-rosquinha",
            "Rosquinha de coco ou leite",
            AISLE,
            Measure.KG,
            "0.35",
            "^(?:(?:BISCOITO|BISC|BIS|BOLACHA) )?(?:ROSQUINHAS?|ROSQ|ROSCA)\\b(?=.*\\b(?:COCO|LEITE|NATA)\\b)"
                    + "|^(?:BISCOITO|BISC)\\b(?: [A-Z]+){1,2} (?:ROSQUINHAS?|ROSQ)\\b(?=.*\\b(?:COCO|LEITE"
                    + "|NATA)\\b)",
            "CHOCOLATE|CHOC|INTEGRAL|GLUTEN|LACTOSE|POLVILHO|PINGA|SALGADA|FARINHA|COBERT[A-Z]*|CONDENSADO|COND"
                    + "|FRUTAS|CREME|QUEIJO|ZERO|RECH[A-Z]*|DOCE DE|VITAO|GLUTEM")
            .alsoKnownAs("rosquinha", "rosquinha mabel"),
        BasicItem.of(
            "biscoito-de-polvilho",
            "Biscoito de polvilho salgado",
            AISLE,
            Measure.KG,
            "0.1",
            "^(?:BISCOITO|BISC|ROSQUINHA|ROSCA)\\b(?=.*\\bPOLVILHO\\b)|^POLVILHO (?:AZEDO )?BISCOITO\\b"
                    + "|^(?:BISCOITO|BISC) GLOBO\\b",
            "DOCE|QUEIJO|CEBOLA|PIMENTA|INTEGRAL|AZEITE|CHIA|PARMESAO|ALHO|TOMATE|MANJERICAO|ERVAS|AZEITONA|LEITE"
                    + "|COCO|CHURRASCO|REQUEIJAO|PICANTE|GOIABADA|CHIMICHURRI|COALHADA|QUEIJAO|CONGELADA|SAPPORO"
                    + "|LIGHT")
            .alsoKnownAs("biscoito globo", "peta", "biscoito polvilho"),
        BasicItem.of(
            "goiabada",
            "Goiabada",
            AISLE,
            Measure.KG,
            "0.3",
            "^(?:DOCE (?:DE )?)?GOIABADA\\b|^DOCE(?: [A-Z]+){1,2} GOIABADA\\b",
            "ZERO|DIET|LIGHT|CREMOSA|CREM|CASCAO|BISNAGA|BOLINHO|BISC[A-Z]*|RECH[A-Z]*|QUEIJO|ACUCAR|CASQUINHA"
                    + "|MOLHO|MINI|BARBECUE|PAO|BALA|TABLETE 25G|CUBOS|FORNEAVEL|BANANADA|PALITO|SACHE|KIT|CREME"
                    + "|PASTOSA|ROMEU|KETCHUP|LISA CREMOSA|UNIDADES|LOWCUCAR|CASEIRA|CACAU|ACAI|RALSTON")
            .alsoKnownAs("doce de goiaba"),
        BasicItem.of(
            "doce-de-leite",
            "Doce de leite cremoso",
            AISLE,
            Measure.KG,
            "0.4",
            "^DOCE (?:DE )?(?:LEITE|LTE)\\b",
            "ZERO|DIET|LIGHT|LACTOSE|BARRA|TABLETE|COCO|AMEIXA|CHOCOLATE|CAFE|AMENDOIM|MARACUJA|CANUDO|PALITO"
                    + "|ARGENTINO|CORTE|BISNAGA|FORNEAVEL|CONFEITEIRO|BALDE|CUBOS|PEDACOS|MINI|BICOLOR|MESCLADO"
                    + "|HAVANNA|GOIABADA|ROLETE|LACT|CHUMBINHO|PACOCA|TABLETES|CANUDINHO|UNIDADES|QUADRADINHO|NOZES"
                    + "|BARRINHA|COM|CHUPAO|BOMBOM|SOUVENIR|LINEA|COLHER|SACHE|CACAU|VITAO")
            .alsoKnownAs("doce de leite"),
        BasicItem.of(
            "pacoca",
            "Paçoca de amendoim",
            AISLE,
            Measure.KG,
            "0.35",
            "^(?:DOCE (?:DE )?)?(?:PACOCAS?|PACOQUITA|PACOQUINHA)\\b"
                    + "|^DOCE(?: DE)? AMENDOIM(?: [A-Z]+){0,2} PACOCA\\b|^DOCE PACOQUITA\\b",
            "ZERO|DIET|CREMOSA|CREME|COBERT[A-Z]*|CHOCOLATE|SORVETE|BOMBOM|WHEY|PROTEIN[A-Z]*|CARNE|PASTA|BALA"
                    + "|LIGHT|BARRA|MINI|TRUFA|PICOLE|FIT|KIT|BLISTER|ACUCAR|ZERO[0-9A-Z]+")
            .alsoKnownAs("paçoquinha", "paçoquita"),
        BasicItem.of(
            "amendoim-japones",
            "Amendoim japonês",
            AISLE,
            Measure.KG,
            "0.15",
            "^AMENDOIM\\b(?=.*\\b(?:JAPONES|JAP|JAPON)\\b)",
            "PIMENTA|WASABI|PICANTE|MIX|OVINHOS|LIMAO|KIT")
            .alsoKnownAs("amendoim"),
        BasicItem.of(
            "amendoim-cru",
            "Amendoim cru",
            AISLE,
            Measure.KG,
            "0.5",
            "^AMENDOIM\\b(?=.*\\b(?:CRU|TIPO 1|GRAO|RUNNER|IN NATURA|VERMELHO|VERM)\\b)",
            "JAPONES|TORRADO|SALGADO|SALG|DESCASCADO SALG|PELE SALG|CROCANTE|TEMPERADO|PASTA|GRANULADO|XEREM"
                    + "|CHOCOLATE|FRITO|COBERT[A-Z]*|DOCE|MIX|SEM PELE|S PELE|COZIDO|ASSADO")
            .alsoKnownAs("amendoim"),
        BasicItem.of(
            "pasta-de-amendoim",
            "Pasta de amendoim integral",
            AISLE,
            Measure.KG,
            "0.5",
            "^(?:PASTA|CREME|PAST)\\b(?: DE)? AMENDOIM\\b(?=.*\\b(?:INTEGRAL|TRADICIONAL|ORIGINAL|NATURAL"
                    + "|TRAD)\\b)",
            "CHOCOLATE|CHOC|AVELA|COCO|WHEY|PROTEIN[A-Z]*|PROT|BRIGADEIRO|LEITE|COOKIES?|MEL|CACAU|PACOCA"
                    + "|BISCOITO|BANANA|CARAMELO|DOCE|BRANCO|CRISPIES|GRANULADO|CONDENSADO|BROWNIE|BEIJINHO|CHURROS")
            .alsoKnownAs("creme de amendoim"),
        BasicItem.of(
            "creme-de-avela",
            "Creme de avelã com cacau",
            AISLE,
            Measure.KG,
            "0.35",
            "^(?:CREME|CR|PASTA)\\b(?=.*\\bAVELA\\b)|^NUTELLA\\b",
            "CORPO|CHANTILLY|LIGHT|ZERO|DIET|WHEY|PROTEIN[A-Z]*|AMENDOIM|CASTANHA|AMENDOA|BALDE|SORVETE|MAOS"
                    + "|HIDRATANTE|MINI|RECHEIO|FORNEAVEL|BRANCO|GO|STICKS|BISC[A-Z]*|LOWCUCAR|LEITE|DUO"
                    + "|MARSHMALLOW|CAPILAR|TRATAMENTO|PENTEAR|COOKIES?|OVOMALTINE|SEM|READY|WAFER|RELAXANTE|SALON")
            .alsoKnownAs("nutella", "creme de avelã"),
        BasicItem.of(
            "geleia-de-morango",
            "Geleia de morango",
            AISLE,
            Measure.KG,
            "0.23",
            "^GELEIA\\b(?=.*\\b(?:MORANGO|MORANG)\\b)",
            "ZERO|DIET|LIGHT|MOCOTO|PIMENTA|ACUCAR|S ACUCAR|AMORA|FRAMBOESA|SACHE|SACHES|100|ORGANICA|REAL"
                    + "|FRUTAS VERMELHAS|BAIXA|LINEA|LOWCUCAR|CHIA|MORA|MINI|ADICAO|BALDE|FIT|STEVIA|ABACAXI"
                    + "|JABUTICABA|ALHO|MEL|AMENDOAS|DAGUA")
            .alsoKnownAs("geleia"),
        BasicItem.of(
            "cereal-de-milho",
            "Cereal matinal de milho",
            AISLE,
            Measure.KG,
            "0.3",
            "^(?:CEREAL|CEREAIS|KELLOGGS|SUCRILHOS|CER)\\b(?=.*\\b(?:CORN ?FLAKES|SUCRILHOS|SUCR|SUCRIL"
                    + "|FLOCOS DE MILHO|MILHO)\\b)",
            "CHOCOLATE|CHOC|MINI|BARRA|BARRINHA|MUCILON|INFANTIL|ARROZ|AVEIA|BOLINHA|MINGAU|INTEGRAL|MEL|MORANGO"
                    + "|BANANA|ZERO|COPO|SNOW|CHOCO|CROCANTE|MILNUTRI|NESTON|TRIGO|NUTRI[A-Z]*|30G|GLUTEN|CRUNCH"
                    + "|LAMEN|KITKAT|OVOMALTINE|RAINBOW|RINGS|MENOS|NATIVE|CHOCOLAT")
            .alsoKnownAs("sucrilhos", "corn flakes", "cereal matinal", "cereal"),
        BasicItem.of(
            "granola",
            "Granola tradicional",
            AISLE,
            Measure.KG,
            "0.8",
            "^GRANOLA\\b(?=.*\\b(?:TRAD|TRADIC|TRADICIONAL|MEL|COMPLETA|CLASSICA|FRUTAS|CASTANHAS?)\\b)",
            "ZERO|DIET|LIGHT|GLUTEN|ACUCAR|CHOCOLATE|CACAU|BARRA|IOGURTE|SALGADA|PROTEIN[A-Z]*|WHEY|VEG[A-Z]*"
                    + "|ORGANICA|LOW|FIT|COCO|MORANGO|KIDS|PREMIUM|GOURMET|COOKIES|CROCANTE|CRUNCH|DARK|TAPIOCA|SEM"
                    + "|S|CHIA|VERMELHAS")
            .alsoKnownAs("granola"),
        BasicItem.of(
            "chocolate-ao-leite",
            "Chocolate ao leite em barra",
            AISLE,
            Measure.KG,
            "0.08",
            "^(?:CHOCOLATE|CHOC|BARRA (?:DE )?CHOCOLATE|TABLETE)\\b(?=.*\\b(?:AO LEITE"
                    + "|LEITE)\\b)(?=.*\\b(?:[789][0-9](?:G|GR|GRS)|1[0-7][0-9](?:G|GR|GRS))\\b)",
            "BRANCO|BCO|AMENDOIM|AVELA|AVELAS|CASTANHAS?|AMENDOAS?|AMEND|ZERO|DIET|LACTOSE|WAFER|BOMBOM|OREO"
                    + "|CROCANTE|COOKIES?|RECH[A-Z]*|MORANGO|CARAMELO|COCO|OVO|MEIO|AMARGO|PASSAS|UVA|BISCOITO"
                    + "|KINDER|LINDT|PO|GOTAS|MARSHMALLOW|FLOCOS|CROC|TRUFA[A-Z]*|PEDACOS|NINHO|MENTA|ORGANICO"
                    + "|CHOCO LEITE|DOCE DE LEITE|CREME|VEG[A-Z]*|AERADO|AMERICANO|BEBIDA|70|GRANULADO|COBERTURA"
                    + "|FORMA|ACHOC[A-Z]*|POTE|BALA|STICKS|PALITO|MILKA|PASCOA|COELHO|MACADAMIA|PISTACHE|LARANJA"
                    + "|FRUTAS|CEREAL|CARAM[A-Z]*|MOUSSE|DUO|NUTS|BEIJO|MISTO|SNACK|TORTA|SORTIDOS?|FERRERO|HAVANNA"
                    + "|TOBLERONE|RITTER|CACAU SHOW|LEITE E|LEITE COM|CONDENSADO|MALTINE|MESCLADO|PACOCA|DIAMANTE"
                    + "|SUFLAIR|ALPINO|PRESTIGIO|SERENATA|BIS|TORTUGUITA|TALENTO|AVEL|GOLDKO|WEDEL|M M")
            .alsoKnownAs("barra de chocolate", "chocolate em barra", "chocolate"),
        BasicItem.of(
            "chocolate-granulado",
            "Chocolate granulado",
            AISLE,
            Measure.KG,
            "0.13",
            "^(?:CHOCOLATE|CHOC|CONFEITO|GRANULADO|GRAN)\\b(?=.*\\b(?:GRANULADO|GRANUL|GRANU|GRAN)\\b)",
            "COLORIDO|COLOR|BRANCO|AMENDOIM|50|CROCANTE|BELGA|FLOCOS|AREIA|MACIO 1|GATO|ADUBO|ZERO|DIET|SAL"
                    + "|ACUCAR|GRANULADOS|GRANDE|SANITARIO|HIGIENICO|MINI|ESPECIAL|RAINBOW|MORANGO|CAFE|SOLUVEL"
                    + "|INSTANTANEO|LEITE 1|KG|LACTOSE|AMARGO|CORES")
            .alsoKnownAs("granulado", "confeito de chocolate", "granulado para brigadeiro"),
        BasicItem.of(
            "batata-palha",
            "Batata palha",
            AISLE,
            Measure.KG,
            "0.12",
            "^(?:BATATA|BAT)\\b(?: [A-Z]+){0,3} PALHA\\b",
            "CEBOLA|CHURRASCO|DOCE|LIGHT|QUEIJO|SALSA|AZEITE|LASCAS|MANDIOCA|INTEGRAL")
            .alsoKnownAs("batata palha"),
        BasicItem.of(
            "salgadinho-de-milho",
            "Salgadinho de milho",
            AISLE,
            Measure.KG,
            "0.1",
            "^(?:SALGADINHO|SALG)\\b(?=.*\\b(?:MILHO|FOFURA|TORCIDA|CHEETOS|FANDANGOS|EBICEN|CHEETO|KERUS"
                    + "|FANDANGO|BILU|PINGO|PINGUINHO|CRISTAL)\\b)",
            "BATATA|AMENDOIM|TRIGO|MANDIOCA|INTEGRAL|DORITOS|KIT|ZERO|BACONZITOS|CEBOLITOS|STAX|MIX|ORGANICO"
                    + "|TORCIDA|TORRESMO|PIPOCA|CAMARAO|OURO|GRAO|TORTILHA|TORTILLA|NACHO|NACHOS|ARROZ|CEBOLA"
                    + "|POPCORNERS|TOSTITOS|AGTAL")
            .alsoKnownAs("salgadinho", "fandangos", "cheetos", "fofura"));

    private SweetItems() {}
}
