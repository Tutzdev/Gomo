package br.com.supermercados.prices.basicitem;

import java.util.List;

final class FrozenItems {

    private static final String AISLE = "Congelados";

    static final List<BasicItem> ALL = List.of(
        BasicItem.of(
            "pao-de-queijo",
            "Pão de queijo congelado",
            AISLE,
            Measure.KG,
            "1",
            "\\bPAO(?: DE)? QUEIJO\\b|\\bPAES(?: DE)? QUEIJO\\b",
            "RECH[A-Z]*|MISTURA|MIST|ASSADO|PRONTO|LANCHE|GLUTEN FIT|WAFFLE|MASSA|FIT|PO|LOW|CHIPS|BISC[A-Z]*"
                    + "|POLVILHO|INTEGRAL|CATUPIRY|CALABRESA|LAC|LACTOSE|VEG[A-Z]*|MULTIGRAOS|CHIA|GOIABADA"
                    + "|REQUEIJAO|PARMESAO|PALITO|CENOURA|BATATA DOCE|BAT|KG PADARIA|SNACK|TEMPERO|AVEIA"
                    + "|MANDIOQUINHA|BURG|DADINHO|NUTELA|REC|PAD|FOLH|PERU|TAPIOCA|PIZZA")
            .alsoKnownAs("pãozinho de queijo"),
        BasicItem.of(
            "batata-frita-congelada",
            "Batata frita congelada",
            AISLE,
            Measure.KG,
            "1",
            "^(?:BATATA|BAT)\\b(?=.*\\b(?:CONG|CONGELADA|CONGEL|CONGELAD|MCCAIN|MC CAIN|BEM BRASIL|PRE FRITA"
                    + "|PREFRITA|PALITO|PRE F)\\b)",
            "DOCE|SMILE|SMILES|NOISETTE|RUSTICA|CRINKLE|ROSTI|CARINHAS?|ONDULADA|OND|CANOA|WEDGES|RECHEADA"
                    + "|RECH[A-Z]*|TEMPERADA|PALHA|PURE|BOLINHA|CASCA|PARMESAO|QUEIJO|CHEDDAR|FOREVER|AIR|AIRFRYER"
                    + "|FRYER|SPIRAL|ESPIRAL|CORTE|DIPPERS|WAFFLE|CHIPS|LETRAS|GRATIN|FORNO|MICRO|BOBS|SNACK|MINI"
                    + "|CUBOS|ALHO|RUST|BACON|FACES|PALITO 1|ELMA|PRINGLES|GOURMET|BUFFET|COM TEMPERO|ERVAS"
                    + "|CROQUETE|TWISTER|GAJOS|ESCAMAS|HASH")
            .alsoKnownAs("batata pré-frita", "batata palito", "batata para fritar"),
        BasicItem.of(
            "hamburguer-congelado",
            "Hambúrguer congelado",
            AISLE,
            Measure.KG,
            "0.67",
            "^(?:HAMB[A-Z]*|BURGER|BURGUER)\\b",
            "FRANGO|FGO|FRG|VEG[A-Z]*|SOJA|PERU|SUIN[OA]|CHURRASCO|PICANHA|COSTELA|ANGUS|FRALDINHA|PLANTA|PLANT"
                    + "|INCRIVEL|PEIXE|SALMAO|TILAPIA|GOURMET|ARTESANAL|WESSEL|PAO|BACON|FUTURO|QUEIJO|CHEDDAR"
                    + "|CALABRESA|DEFUMADO|FAZENDA FUTURO|MATURATTA|BLEND|GRAO|LENTILHA|CHICKEN|PORTAL|PREMIUM"
                    + "|BLACK|WAGYU|ERVILHA|CORDEIRO|CHESTER|PRONTO|MICRO|MINI|TOFU|KIT|FACIL|SMASH|BURG PLANT"
                    + "|COGUMELO|SOFT|STEAKHOUSE|GRILL|PORCO|MOSTARDA|CEBOLA|MOLHO|BALA|BRINQUEDO|FORMA|PRENSA"
                    + "|EMBALAGEM|FINI|TOSCANA|CUPIM|ALCATRA|PERNIL|LOMBO|BISCOITO|SABOR|HAMBURGUEIR[AO]|TOTALPLAST"
                    + "|THERM|HAMBURGUERIA")
            .alsoKnownAs("hambúrguer", "hamburger", "carne de hambúrguer"),
        BasicItem.of(
            "empanado-de-frango",
            "Empanado de frango (nuggets)",
            AISLE,
            Measure.KG,
            "0.3",
            "^(?:NUGGETS?|EMPANADOS?|EMP|STEAK|CHICKEN)\\b(?=.*\\b(?:FRANGO|FGO|FRG|TRADICIONAL|TRAD|NUGGETS?"
                    + "|CHICKEN)\\b)",
            "PEIXE|MERLUZA|TILAPIA|QUEIJO|LEGUMES|RECH[A-Z]*|VEG[A-Z]*|PRESUNTO|SOJA|CROCANTE FILE|ESPINAFRE"
                    + "|PLANTA|INCRIVEL|PIZZA|GOURMET|COXINHA|CATUPIRY|FILE|PEITO|MILHO|FILEZINHO|MOLHO|POPCORN"
                    + "|CHEDDAR|BROCOLIS|SASSAMI|MILANESA|CARNE|BOVINO|PLANT|TIRINHAS?|SUPERCROCK|XTREME|BACON|AIR"
                    + "|MISTURA|FARINHA|PRONTO|CEBOLA|CHURRASCO|CORDON|WINGS|PICANTE|APIMENTAD[OA]|QUEIJOS|OREGANO"
                    + "|CENOURA|NACHO|MOLHOS")
            .alsoKnownAs("nuggets", "empanado", "steak de frango"),
        BasicItem.of(
            "lasanha-congelada",
            "Lasanha à bolonhesa congelada",
            AISLE,
            Measure.KG,
            "0.6",
            "^(?:LASANHA|LAS)\\b(?=.*\\bBOLON[A-Z]*\\b)",
            "VEG[A-Z]*|SOJA|LIGHT|MASSA|PLANTA|LEVE|BERINJELA|QUEIJOS|FRANGO|ABOBRINHA|FIT|PALMITO|MOLHO|GLUTEN"
                    + "|FATIA|COXINHA|INCRIVEL|PERU|VERDE")
            .alsoKnownAs("lasanha", "lasanha pronta"),
        BasicItem.of(
            "pizza-mussarela",
            "Pizza de muçarela congelada",
            AISLE,
            Measure.KG,
            "0.44",
            "^PIZZA\\b(?=.*\\b(?:MUSSARELA|MUCARELA|MUSS|MUSSA|MUSSAR|MOZZARELLA|MUSSAREL)\\b)",
            "CALABRESA|PRESUNTO|FRANGO|MINI|BROTO|BROTINHO|VEG[A-Z]*|GLUTEN|LACTOSE|INTEGRAL|MASSA|PEPERONI"
                    + "|PEPPERONI|LOMBO|TOMATE SECO|BUFALA|QUATRO|ATUM|CATUPIRY|PESTO|RUCULA|ARTESANAL|FATIA|KG"
                    + "|MORT|PRES")
            .alsoKnownAs("pizza", "pizza congelada"),
        BasicItem.of(
            "pizza-calabresa",
            "Pizza de calabresa congelada",
            AISLE,
            Measure.KG,
            "0.44",
            "^PIZZA\\b(?=.*\\b(?:CALABRESA|CALAB|CALABR|CALABRES)\\b)",
            "FRANGO|MINI|BROTO|BROTINHO|VEG[A-Z]*|GLUTEN|LACTOSE|INTEGRAL|MASSA|PRESUNTO|ARTESANAL|FATIA|KG|MOIDA"
                    + "|CATUPIRY|JALAPENO|BORDA|GOUMERT|GOURMET|OLIVA")
            .alsoKnownAs("pizza", "pizza congelada"),
        BasicItem.of(
            "polpa-de-acerola",
            "Polpa de acerola congelada",
            AISLE,
            Measure.KG,
            "0.1",
            "^POLPA\\b(?=.*\\bACEROLA\\b)",
            "SUCO|NECTAR|MIX|LARANJA|DETOX|IOG[A-Z]*|GELEIA|SORVETE|ORGANICA|BEBIDA|MANGA|ABACAXI|MORANGO")
            .alsoKnownAs("polpa de fruta", "polpa"),
        BasicItem.of(
            "polpa-de-maracuja",
            "Polpa de maracujá congelada",
            AISLE,
            Measure.KG,
            "0.1",
            "^POLPA\\b(?=.*\\bMARACUJA\\b)",
            "SUCO|NECTAR|MIX|LARANJA|DETOX|IOG[A-Z]*|GELEIA|SORVETE|ORGANICA|BEBIDA|MANGA|ABACAXI|MORANGO")
            .alsoKnownAs("polpa de fruta", "polpa"),
        BasicItem.of(
            "sorvete",
            "Sorvete em pote",
            AISLE,
            Measure.L,
            "1.5",
            "^SORVETE\\b(?=.*\\b(?:1 5L|1 5LT|1 5LTS|2L|2LT|1 8L|1 8LT|1 5|1500ML|2000ML|2LTS|1 5 L|1 8 L|2 L)\\b)",
            "ZERO|LACTOSE|ACAI|VEG[A-Z]*|PALITO|PICOLE|BOLO|CONE|CASQUINHA|BEN JERRYS|HAAGEN|DIET|LIGHT|COBERTURA"
                    + "|FORMA|TACA|POTE VAZIO|PO|ISOPOR|CALDA")
            .alsoKnownAs("sorvete de pote"),
        BasicItem.of(
            "brocolis-congelado",
            "Brócolis congelado",
            AISLE,
            Measure.KG,
            "0.3",
            "^BROCOLIS\\b(?=.*\\b(?:CONG|CONGELADOS?|CONGEL|DAUCY|IQF|FLORETES?|FLORETE|COPACOL|SWIFT|PRATIGEL"
                    + "|BONDUELLE|GRANO|SEARA|MCCAIN)\\b)",
            "COUVE|MIX|CENOURA|ORGANICO|RISOTO|ARROZ|CREME|GRATINADO|QUEIJO|SOPA|NINJA UN|BANDEJA|PURE")
            .alsoKnownAs("brócolis"));

    private FrozenItems() {}
}
