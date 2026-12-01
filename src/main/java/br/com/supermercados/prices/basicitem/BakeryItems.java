package br.com.supermercados.prices.basicitem;

import static br.com.supermercados.prices.basicitem.SharedExclusions.READY_MEALS;

import java.util.List;

final class BakeryItems {

    private static final String AISLE = "Padaria";

    static final List<BasicItem> ALL = List.of(
        BasicItem.of(
            "pao-de-hamburguer",
            "Pão de hambúrguer",
            AISLE,
            Measure.KG,
            "0.4",
            "\\bPAO\\b(?: [A-Z0-9]+){0,4} HAMB(?:U|UR)?(?:R|RG|G)",
            "GLUTEN|" + READY_MEALS)
            .alsoKnownAs("pão de hamburger", "pão para lanche"),
        BasicItem.of(
            "pao-de-forma",
            "Pão de forma tradicional",
            AISLE,
            Measure.KG,
            "0.45",
            "\\bPAO\\b(?: [A-Z0-9]+){0,2} FORMA\\b",
            "INTEGRAL|INTEG[A-Z]*|INT|GRAOS|GLUTEN|GLUTEM|GLU|ZERO|ZEROS|LIGHT|AVEIA|CENTEIO|PROTEINA|PROTEINAS"
                    + "|CHIA|BRIOCHE|SEMENTES|LINHACA|MULTIGRAOS|1[0-9] ?GR(?:A|AOS)?|100 I|ABOBOR[A-Z]*|CAST[A-Z]*"
                    + "|CRANB[A-Z]*|FRUT[A-Z]*|MACA|COCO|MILHO|CANELA|PASSAS|QUINOA|NOZES|AUSTRALIANO|"
                    + READY_MEALS)
            .alsoKnownAs("pão de sanduíche", "pão de caixa", "pão fatiado"),
        BasicItem.of(
            "pao-frances",
            "Pão francês",
            AISLE,
            Measure.KG,
            "1",
            "\\bPAO\\b(?: [A-Z0-9]+){0,1} (?:FRANCES|CARIOQUINHA)\\b|^PAO DE SAL\\b",
            "CONGELAD[OA]|PRE ASSADO|MINI|TAPIOCA|INTEGRAL|MISTURA|GRAOS|GLUTEN|GLUTEM|SCHAR|"
                    + READY_MEALS)
            .alsoKnownAs("pão", "pãozinho", "pão de sal", "cacetinho", "carioquinha"),
        BasicItem.of(
            "pao-de-forma-integral",
            "Pão de forma integral",
            AISLE,
            Measure.KG,
            "0.45",
            "\\bPAO\\b(?: [A-Z0-9]+){0,2} FORMA\\b(?=.*\\b(?:INTEGRAL|INTEG|INT|100 I)\\b)",
            "GLUTEN|GLUTEM|GLU|ZERO|ZEROS|LIGHT|BRIOCHE|PROTEINAS?|LOW CARB|GRAOS|MULTIGRAOS|1[0-9] ?GR(?:A|AOS)?"
                    + "|CAST[A-Z]*|FRUT[A-Z]*|CENTEIO|AVEIA|QUINOA|LINHACA|CHIA|AUSTRALIANO|UVA|PASSAS?|CHOCOLATE"
                    + "|CRANBERRY|LARANJA|MINI|CACAU|MEL|MULTICEREAIS|SEM CASCA|S CASCA|" + READY_MEALS)
            .alsoKnownAs("pão integral"),
        BasicItem.of(
            "pao-de-hot-dog",
            "Pão de hot dog",
            AISLE,
            Measure.KG,
            "0.3",
            "\\bPAO\\b(?: [A-Z0-9]+){0,4} (?:HOT ?DOG|HOTDOG|CACHORRO QUENTE)",
            "GLUTEN|GLUTEM|SALSICHA|MOLHO|INTEGRAL|BRIOCHE|MINI|KIT")
            .alsoKnownAs("pão de cachorro quente", "pão de cachorro-quente", "pão hotdog"),
        BasicItem.of(
            "bisnaguinha",
            "Bisnaguinha",
            AISLE,
            Measure.KG,
            "0.3",
            "^(?:PAO )?(?:BISNAGUINHAS?|BISNAGUITO|BISNAGA)\\b|^PAO\\b(?: [A-Z0-9]+){1,3} BISNAGUINHAS?\\b",
            "GLUTEN|INTEGRAL|ZERO|RECHEAD[OA]|GOTAS|CHOCOLATE|CREME|MOSTARDA|PICANTE|PLASDURAN|TRITEC|PLASTICO"
                    + "|MAIONESE|KETCHUP|QUEIJO|MEL|MELEXPRESSAO|CENOURA|INT|BRIOCHE|CHAPA|EGG|ABOBORA|MILHO"
                    + "|CONDENSADO|" + READY_MEALS)
            .alsoKnownAs("bisnaga", "pão bisnaguinha"),
        BasicItem.of(
            "pao-sovado",
            "Pão sovado",
            AISLE,
            Measure.KG,
            "0.5",
            "\\bPAO\\b(?: [A-Z0-9]+){0,2} SOVADO\\b",
            "GLUTEN|INTEGRAL|" + READY_MEALS)
            .alsoKnownAs("pão caseiro", "sovadinho"),
        BasicItem.of(
            "torrada",
            "Torrada tradicional",
            AISLE,
            Measure.KG,
            "0.14",
            "^TORRADAS?\\b",
            "INTEGRAL|INTEG|INT|INTEGR[A-Z]*|GRAOS|MULTIGRAOS|MULTIG[A-Z]*|GLUTEN|LIGHT|ALHO|CANAPE|MINI|CEBOLA"
                    + "|QUEIJO|OREGANO|PIZZA|ZERO|AZEITE|PETIT|FIBRAS|CENTEIO|MANTEIGA|SWEET|DOCE|AMANTEIGADA"
                    + "|LACTOSE|LEVE|CEREAIS|AZEITONAS?|ERVAS|TOMATE|MULTI|MULTICEREAIS|CEREALE|COCO|OKOSHI|MARETTI"
                    + "|CANAPES?|PERU|BACON|CALABRESA|PARMESAO|TAPIOCA|ARROZ|CACAU|CHEFE|SIRIO|GLUTEM|AVEIA|VEG"
                    + "|AMINNA|FHOM|MELBA|ACUCAR|BRUSCHETA|PIMENTA|SALSA|TEMP|MILHO|GRANOLA|CHIA|QUINOA|LINHACA"
                    + "|ORGANICO|GOURMET|CANELA|PASSAS|TOM|CEBOLASALSA|" + READY_MEALS)
            .alsoKnownAs("torradinha"),
        BasicItem.of(
            "panetone-de-frutas",
            "Panetone de frutas",
            AISLE,
            Measure.KG,
            "0.4",
            "^PANET?TONE\\b(?=.*\\b(?:FRUTAS?|CRISTALIZADAS|TRADICIONAL|TRAD)\\b)",
            "CHOC[A-Z]*|GOTAS?|TRUFAD[OA]|RECHE[A-Z]*|MOUSSE|AVELA|DOCE|LEITE|BRIGADEIRO|SEM|ZERO|DIET|INTEGRAL"
                    + "|GLUTEN|LATA|MINI|ALPINO|KIT KAT|KITKAT|PISTACHE|MARACUJA|LIMAO|MORANGO|CREME|NOZES"
                    + "|OVOMALTINE|NUTELLA|CARAMELO|GOURMET|PREMIUM|LACTA|GAROTO|HERSHEYS?|OREO|SALGADO|CHOCOTONE"
                    + "|MALTINE|LAKA|COOKIE|PREST[A-Z]*|MEIO|BRANCO|TRES|CAPPUCCINO|BAUNILHA|LIMONE|TIRAMISU|PET"
                    + "|DOG|VEG[A-Z]*|PUDIM|TALENTO|CEREJA|SENSACAO|CLASSICO ITALIANO|BANOFFEE?|BROWNIE|DAMASCO"
                    + "|TIRAMISSU|INFANTIL|AMINNA|BITES|TRUFAS?|TOMMY|PEPPA|HELLO")
            .alsoKnownAs("panettone"),
        BasicItem.of(
            "panetone-de-chocolate",
            "Panetone com gotas de chocolate",
            AISLE,
            Measure.KG,
            "0.4",
            "^CHOCOT?TONE\\b|^PANET?TONE\\b(?: [A-Z0-9]+){0,5} (?:GOTAS?|CHOC|CHOCOL?|CHOCOLATE)\\b",
            "TRUFAD[OA]|RECHE[A-Z]*|MOUSSE|AVELA|DOCE|BRIGADEIRO|ZERO|DIET|INTEGRAL|GLUTEN|LATA|MINI|ALPINO"
                    + "|KIT KAT|KITKAT|PISTACHE|MARACUJA|LIMAO|MORANGO|CREME|NOZES|OVOMALTINE|NUTELLA|CARAMELO"
                    + "|GOURMET|PREMIUM|LACTA|HERSHEYS?|OREO|MALTINE|LAKA|COOKIE|PREST[A-Z]*|MEIO|BRANCO|TRES"
                    + "|CAPPUCCINO|BAUNILHA|DUO|TOFFEE|PET|DOG|VEG[A-Z]*|PUDIM|TALENTO|CEREJA|SENSACAO|FRUTAS?"
                    + "|COBERTURA|COBERTO|DUPLO|BELGA|LACTOSE|CHOCOLATUDO|TRIPLO|SNICKERS|LINDT|FINI|TOMMY|CARS"
                    + "|INFANTIL|PACOCA|AMINNA|UNICORNIO|DENTADURA|BITES|LARANJA|UVA|TURBO|BRANC|TRUFA|MAXI|TEENS")
            .alsoKnownAs("chocotone", "panettone de chocolate", "chocottone"));

    private BakeryItems() {}
}
