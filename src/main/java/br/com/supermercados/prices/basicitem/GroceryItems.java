package br.com.supermercados.prices.basicitem;

import static br.com.supermercados.prices.basicitem.SharedExclusions.READY_MEALS;

import java.util.List;

final class GroceryItems {

    private static final String AISLE = "Mercearia";

    static final List<BasicItem> ALL = List.of(
        BasicItem.of(
            "arroz-branco",
            "Arroz branco tipo 1",
            AISLE,
            Measure.KG,
            "5",
            "^(?:ARROZ|[0-9]ARROZ)\\b",
            "INTEGRAL|PARBO|PARBOILIZADO|PARBOLIZADO|ARBOREO|ARBORIO|JAPONES|GOHAN|SELVAGEM|NEGRO|VERMELHO|CATETO"
                    + "|BASMATI|JASMIM|BIRO|DOCE|FLOCOS|GRAOS|CARRETEIRO|RISOTO|ORIENTAL|SUSHI|TIPO 2|ERVAS|MILANES"
                    + "|GREGO|GREGA|BROCOLIS|ALHO|CEBOLA|COMBO|FARINHA|CREME|SELV|INTEG[A-Z]*|INTGRAL|CARNAROLI|CARNA"
                    + "|ARBOR|PARB[A-Z]*|COZ|VERM|CEREAIS|PRETO|CURRY|FUNGHI|SASANISHIKI|PAELLA|TILAPIA|COUVE|FEIJOADA"
                    + "|MOMIJI|RISO|RISOTOS|VEGETAIS|KANGAI|ITALIANO|" + READY_MEALS)
            .alsoKnownAs("arroz", "arroz agulhinha", "arroz 5 kg"),
        BasicItem.of(
            "feijao-carioca",
            "Feijão carioca",
            AISLE,
            Measure.KG,
            "1",
            "\\bFEIJAO\\b(?: [A-Z0-9]+){0,4} (?:CARIOCA|CARIOC|CARIO|CARI|CAR)\\b"
                    + "|\\bCARIOCA\\b(?: [A-Z0-9]+){0,3} FEIJAO\\b",
            "FEIJOADA|LATA|CONGELAD[OA]|TIPO 2|FUGINI|FUGIN|SACHE|" + READY_MEALS)
            .alsoKnownAs("feijão", "feijão carioquinha"),
        BasicItem.of(
            "feijao-preto",
            "Feijão preto",
            AISLE,
            Measure.KG,
            "1",
            "\\bFEIJAO\\b(?: [A-Z0-9]+){0,4} PRETO\\b",
            "FEIJOADA|LATA|CONGELAD[OA]|ORGANICO|TIPO 2|FUGINI|FUGIN|SACHE|" + READY_MEALS),
        BasicItem.of(
            "acucar-refinado",
            "Açúcar refinado",
            AISLE,
            Measure.KG,
            "1",
            "^(?:ACUCAR|[0-9]ACUCAR)\\b(?: [A-Z0-9]+){0,3} (?:REFINADO|REF)\\b",
            "LIGHT|DIET|SACHE|SACHES|CONFEITEIRO|" + READY_MEALS)
            .alsoKnownAs("açúcar", "açúcar branco"),
        BasicItem.of(
            "acucar-cristal",
            "Açúcar cristal",
            AISLE,
            Measure.KG,
            "5",
            "^(?:ACUCAR|[0-9]ACUCAR)\\b(?: [A-Z0-9]+){0,3} CRISTAL\\b",
            "ORGANICO|ORG|ORGAN|SACHE|SACHES|" + READY_MEALS)
            .alsoKnownAs("açúcar"),
        BasicItem.of(
            "oleo-de-soja",
            "Óleo de soja",
            AISLE,
            Measure.L,
            "0.9",
            "^(?:OLEO|[0-9]OLEO)\\b(?: [A-Z0-9]+){0,2} SOJA\\b",
            "SPRAY|COMPOSTO|MISTO|AZEITE|SARDINHA|ATUM|ORGANICO|ORGANIC|PIMENTA|" + READY_MEALS)
            .alsoKnownAs("óleo", "óleo de cozinha", "azeite de soja"),
        BasicItem.of(
            "cafe-em-po",
            "Café torrado e moído",
            AISLE,
            Measure.KG,
            "0.5",
            "^(?:CAFE|[0-9]CAFE)\\b(?!.*\\b(?:SOLUVEL|CAPSULAS?|CAPPUCCINO|GRAOS?|BEBIDA|COLD|LEITE|SACHE|DESCAFEINADO"
                    + "|FILTRO|COADOR|INSTANTANEO|ORIGINAL NESCAFE|NESCAFE|DOLCE|TRES|CHOCOLATE|COLOMBIANO|ARABICA)\\b)",
            "GOURMET|GOURME|ORGANICO|DESC[A-Z]*|DECAF|SOLU[A-Z]*|REFI[A-Z]*|LIOFILIZADO|DRIP|NESPRESSO|STARBUCKS"
                    + "|GRAN|VD|RITUAIS?|MUNDO|PORTIN|SOL|" + READY_MEALS)
            .alsoKnownAs("café", "café em pó", "pó de café"),
        BasicItem.of(
            "farinha-de-trigo",
            "Farinha de trigo",
            AISLE,
            Measure.KG,
            "1",
            "\\bFARINHA\\b(?: [A-Z0-9]+){0,1} TRIGO\\b",
            "INTEGRAL|FERMENTO|PASTEL|PIZZA|SALGADOS|PANIFICACAO|ROSCA|BOLO|TEMPURA|EMPANAR|KIBE|QUIBE|MISTURA"
                    + "|ORGANICA|CASCA|" + READY_MEALS)
            .alsoKnownAs("farinha", "trigo"),
        BasicItem.of(
            "macarrao-espaguete",
            "Macarrão espaguete",
            AISLE,
            Measure.KG,
            "0.5",
            "\\b(?:ESPAGUETE|SPAGHETTI|SPAGUETTI|ESPAGUETI)\\b",
            "INTEGRAL|INTEGRALI|ARROZ|GLUTEN|CEREALI|PALMITO|CENOURA|ABOBRINHA|LEGUMES|INSTANTANEO|LAMEN"
                    + "|MOLHO|CONGELAD[OA]|GRAO DE BICO|LENTILHA|DOLCE GABBANA|NISSIN|ORGANICA|INTEGRALE|" + READY_MEALS)
            .alsoKnownAs("macarrão", "espaguete", "spaghetti", "massa"),
        BasicItem.of(
            "sal-refinado",
            "Sal refinado",
            AISLE,
            Measure.KG,
            "1",
            "^(?:SAL|[0-9]SAL)\\b(?: [A-Z0-9]+){0,3} REFINADO\\b|^SAL [A-Z]+ 1 ?KG$",
            "LIGHT|SACHE|SACHES|HIMALAIA|ROSA|GROSSO|PARRILLA|SALEIRO|" + READY_MEALS)
            .alsoKnownAs("sal", "sal de cozinha"),
        BasicItem.of(
            "arroz-parboilizado",
            "Arroz parboilizado",
            AISLE,
            Measure.KG,
            "5",
            "^[0-9]?ARROZ\\b(?=.*\\bPARB[A-Z]*\\b)",
            "INTEGRAL|INTEG|INT|TIPO 2|GRAOS|FEIJAO|COMBO|SAQUINHOS?|CURTIRISO|UNCLE|ORGANICO|" + READY_MEALS)
            .alsoKnownAs("arroz parbolizado"),
        BasicItem.of(
            "arroz-integral",
            "Arroz integral",
            AISLE,
            Measure.KG,
            "1",
            "^[0-9]?ARROZ\\b(?=.*\\b(?:INTEGRAL|INTEG)\\b)",
            "GRAOS|VERMELHO|VERM|PRETO|NEGRO|SELVAGEM|CATETO|BASMATI|JASMIM|QUINOA|CEREAIS|FARINHA|FLOCOS"
                    + "|ORGANICO|ORG|LEGUMES|VEGETAIS|MIX|JAPONES|SETE|7|CULINARIO|BOLINHO|RISOTO|CARRETEIRO"
                    + "|SEMENTES|VITAMINADO|CARAMELIZADO|RARIS|QUINUA|MINUTO|CASEIRO|UNCLE|SAQUINHOS?|ALBARUSKA"
                    + "|KARUI|BAG|BOIL|" + READY_MEALS),
        BasicItem.of(
            "feijao-branco",
            "Feijão branco",
            AISLE,
            Measure.KG,
            "1",
            "^FEIJAO\\b(?: [A-Z0-9]+){0,3} (?:BRANCO|BCO)\\b",
            "LATA|CONSERVA|CONGELADO|ORGANICO|SACHE|ITALIANO|RAIOLA|PRE|VAPOR|FRADINHO|" + READY_MEALS),
        BasicItem.of(
            "feijao-vermelho",
            "Feijão vermelho",
            AISLE,
            Measure.KG,
            "1",
            "^FEIJAO\\b(?: [A-Z0-9]+){0,3} (?:VERMELHO|VERM)\\b",
            "LATA|CONSERVA|CONGELADO|ORGANICO|SACHE|AZUKI|PRE|VAPOR|" + READY_MEALS),
        BasicItem.of(
            "feijao-fradinho",
            "Feijão fradinho",
            AISLE,
            Measure.KG,
            "1",
            "^FEIJAO\\b(?: [A-Z0-9]+){0,3} FRADINHO\\b",
            "LATA|CONSERVA|CONGELADO|ORGANICO|FARINHA|" + READY_MEALS)
            .alsoKnownAs("feijão de corda"),
        BasicItem.of(
            "lentilha",
            "Lentilha",
            AISLE,
            Measure.KG,
            "0.5",
            "^LENTILHA\\b",
            "LATA|CONSERVA|CONGELADA|ORGANICA|VERMELHA|ROSA|PRETA|MACARRAO|BONDUELLE|QUERO|VAPOR|CANADENSE EM|PRE"
                    + "|CORAL|" + READY_MEALS),
        BasicItem.of(
            "grao-de-bico",
            "Grão-de-bico seco",
            AISLE,
            Measure.KG,
            "0.5",
            "^GRAO (?:DE )?BICO\\b",
            "LATA|CONSERVA|CONGELADO|ORGANICO|BONDUELLE|QUERO|VAPOR|ODERICH|PREDILECTA|FUGINI|RAIOLA|FARINHA"
                    + "|FARELO|CROCANTE|TORRADO|200G|170G|265G|VIDRO|SALGADO|CAIXA|CX|HUMUS|LA PASTINA|HEMMER|GOYA"
                    + "|AO NATURAL|SACHE|OLE|" + READY_MEALS)
            .alsoKnownAs("grão de bico"),
        BasicItem.of(
            "milho-de-pipoca",
            "Milho de pipoca",
            AISLE,
            Measure.KG,
            "0.5",
            "^MILHO\\b(?: [A-Z0-9]+){0,3} (?:PIPOCA|PIP)\\b|^PIPOCA\\b(?: [A-Z0-9]+){0,2} (?:PREMIUM|GRAO|GRAOS"
                    + "|MILHO)\\b|^MILHO PIPOCA\\b",
            "MICRO|MICROONDAS|MICROONDA|MANTEIGA|DOCE|POPCORN|ORGANICO|ORG|PRONTA|CARAMELO|SALGADA|QUEIJO|KIT|POTE")
            .alsoKnownAs("pipoca", "milho para pipoca"),
        BasicItem.of(
            "pipoca-de-micro-ondas",
            "Pipoca de micro-ondas",
            AISLE,
            Measure.KG,
            "0.1",
            "\\b(?:PIPOCA|POP ?CORN|POPCORN)\\b(?=.*\\bMICRO[A-Z]*\\b)|^PIPOCA(?: [A-Z]+){0,3} (?:MIC|MICR"
                    + "|MICRO)\\b|\\b(?:MICRO|MICROONDAS)\\b(?=.*\\bPIPOCA\\b)",
            "DOCE|CARAMELO|CHOCOLATE|LEITE|BRIGADEIRO|CARAM[A-Z]*|KIT|BACIA|POTE|PANELA|CHOC")
            .alsoKnownAs("pipoca de microondas"),
        BasicItem.of(
            "fuba",
            "Fubá",
            AISLE,
            Measure.KG,
            "1",
            "^FUBA\\b|^FARINHA (?:DE )?MILHO FUBA\\b",
            "CREME DE|CREMOSO|MISTURA|BOLO|ORGANICO|INTEGRAL|BRANCO|PRE COZIDO|POLENTA|PRE|PRECOZID[A-Z]*"
                    + "|INSTANTANEO|" + READY_MEALS)
            .alsoKnownAs("fubá mimoso", "farinha de milho"),
        BasicItem.of(
            "flocao-de-milho",
            "Flocão de milho (cuscuz)",
            AISLE,
            Measure.KG,
            "0.5",
            "\\bFLOCAO\\b|\\bFLOCOS DE MILHO\\b(?=.*\\b(?:PRE|CUSCUZ|500G|500GR)\\b)|^CUSCUZ\\b(?=.*\\bMILHO\\b)"
                    + "|^(?:FAR|FARINHA)\\b(?=.*\\bMILHO\\b)(?=.*\\b(?:FLOCOS|FLOCADA|FLOC|CUSCUZ)\\b)",
            "AVEIA|ARROZ|CEREAL|MATINAL|ACUCAR|BAO|MARROQUINO|CUSCUZEIRA|TEMPERADO|ORGANICO|INTEGRAL|SUCRILHOS"
                    + "|BISCOITO|SALGADINHO|SNACK|BARRA|KIT|SOPA")
            .alsoKnownAs("cuscuz", "flocos de milho", "farinha de milho flocada"),
        BasicItem.of(
            "farinha-de-mandioca",
            "Farinha de mandioca",
            AISLE,
            Measure.KG,
            "1",
            "^(?:FARINHA|FAR)\\b(?: [A-Z0-9]+){0,3} (?:MANDIOCA|MAND|MANDIO)\\b",
            "TEMP|TEMPER[A-Z]*|FAROFA|BACON|CEBOLA|ALHO|PIMENTA|COPIOBA|DOCE|POLVILHO|AZEDO|BIJUZADA|PICANHA"
                    + "|COSTELINHA|ORGANICA|ALHO|CALABRESA|MANTEIGA|DENDE|" + READY_MEALS)
            .alsoKnownAs("farinha crua", "farinha torrada", "farinha de mesa"),
        BasicItem.of(
            "farinha-de-rosca",
            "Farinha de rosca",
            AISLE,
            Measure.KG,
            "0.5",
            "^(?:FARINHA|FAR)\\b(?: [A-Z0-9]+){0,3} ROSCA\\b",
            "GLUTEN|TEMPERADA|PANKO|INTEGRAL|TARESSU|EMPANADOS|" + READY_MEALS)
            .alsoKnownAs("farinha para empanar"),
        BasicItem.of(
            "polvilho-doce",
            "Polvilho doce",
            AISLE,
            Measure.KG,
            "1",
            "^POLVILHO\\b(?: [A-Z0-9]+){0,3} DOCE\\b",
            "AZEDO|ORGANICO|" + READY_MEALS)
            .alsoKnownAs("fécula de mandioca", "goma seca"),
        BasicItem.of(
            "polvilho-azedo",
            "Polvilho azedo",
            AISLE,
            Measure.KG,
            "1",
            "^POLVILHO\\b(?: [A-Z0-9]+){0,3} AZEDO\\b",
            "ORGANICO|" + READY_MEALS),
        BasicItem.of(
            "amido-de-milho",
            "Amido de milho",
            AISLE,
            Measure.KG,
            "0.5",
            "^AMIDO\\b|^MAIZENA\\b",
            "BISC|BISCOITO|MINGAU|CREMOGEMA|CHOCOLATE|MORANGO|BAUNILHA|ARROZ|BATATA|MANDIOCA|ROUPA|PASSAR|"
                    + READY_MEALS)
            .alsoKnownAs("maizena", "maisena"),
        BasicItem.of(
            "tapioca",
            "Goma de tapioca",
            AISLE,
            Measure.KG,
            "0.5",
            "^(?:GOMA|MASSA|MASSA PRONTA|FARINHA|FECULA)?(?: [A-Z]+){0,2} ?TAPIOCA\\b",
            "GRANULADA|SAGU|FLOCADA|CHIA|RECHE[A-Z]*|MIX|CEREAL|DADINHO|DADINHOS|CHIPS|BEIJU|BISC[A-Z]*|CROCANTE"
                    + "|SNACK|SNACKS|PIPOCA|TAPIOQUEIRA|FRIGIDEIRA|PANELA|COLORIDA|BETERRABA|CENOURA|ESPINAFRE"
                    + "|TORRADA|SABOR|COCO|POLVILHO|FLOCOS|BOLINHA|CUSCUZ|PAO|PALITO|GRANUL|PIZZA|WRAP|BOLO|QUEIJO"
                    + "|GRAN|GRANOLA|INTEGRAL|CREPIOCA|PANQUECA|GARLIC|ORGANICA|BATATA|GRANULAD")
            .alsoKnownAs("tapioca", "beiju", "massa de tapioca"),
        BasicItem.of(
            "aveia-em-flocos",
            "Aveia em flocos",
            AISLE,
            Measure.KG,
            "0.2",
            "^AVEIA\\b",
            "BEBIDA|BEB|LEITE|GLUTEN|ORGANICA|ORG|FARINHA|FARELO|BISC[A-Z]*|COOKIE|MEL|FRUTAS|MACA|BANANA"
                    + "|CHOCOLATE|CACAU|INSTANTANEA|VITAMINA|OVERNIGHT|MORANGO|CREME|BAUNILHA|HIDRATANTE|SH"
                    + "|SABONETE|ML|NUDE|PROTEINA|COCO|CANELA|DELICE|MINGAU|GRAOS E|CHIA|LEITE|MIX|DOCE|SACHE|DREAM"
                    + "|OATS|NATURAL LIFE|GLUTE|GLUTEM|GLUT|JASMINE|JASMINEFLOCOS|VITALIN|SUPLY|DROETKER|LINHACA"
                    + "|LAMINADA")
            .alsoKnownAs("aveia", "aveia quaker", "flocos de aveia"),
        BasicItem.of(
            "canjica-branca",
            "Canjica de milho branca",
            AISLE,
            Measure.KG,
            "0.5",
            "^(?:CANJICA|MILHO (?:PARA |P )?CANJICA|MUNGUNZA)\\b",
            "AMARELA|DOCE|PRONTA|COCO|CREMOSA|CHOCOLATE|LEITE|LATA|CANJIQUINHA|PACOCA|AMENDOIM|QUIRERA|VERMELHA"
                    + "|INSTANTANEA|XEREM|VAPZA|COZIDA|OKOSHI|SAL")
            .alsoKnownAs("canjica", "mungunzá", "milho para canjica"),
        BasicItem.of(
            "canjiquinha",
            "Canjiquinha",
            AISLE,
            Measure.KG,
            "1",
            "^(?:CANJIQUINHA|QUIRERA|QUIRERINHA|XEREM)\\b",
            "PRONTA|COSTELINHA|PASSAROS|PASSARO|RACAO|" + READY_MEALS)
            .alsoKnownAs("quirera", "xerém"),
        BasicItem.of(
            "fermento-quimico",
            "Fermento químico em pó",
            AISLE,
            Measure.KG,
            "0.1",
            "^(?:FERMENTO|FERM)\\b(?=.*\\b(?:ROYAL|PO|QUIMICO|QUIM|MONOPOL|TRISANTI|DONA BENTA|APTI|OETKER"
                    + "|FLEISCHMANN)\\b)",
            "BIOLOGICO|BIOL|BIO|SECO|FRESCO|PAO|PAES|PIZZA|LEVAIN|NATURAL|INST|INSTANTANEO|SACHE 10G|BIOLO")
            .alsoKnownAs("fermento", "pó royal", "fermento para bolo"),
        BasicItem.of(
            "fermento-biologico",
            "Fermento biológico seco",
            AISLE,
            Measure.KG,
            "0.01",
            "^(?:FERMENTO|FERM)\\b(?=.*\\b(?:BIOLOGICO|BIOL|BIO|SECO|INSTANTANEO)\\b)",
            "FRESCO|QUIMICO|LEVAIN|REFRIGERADO|NATURAL|TABLETE")
            .alsoKnownAs("fermento para pão", "fermento de pão"),
        BasicItem.of(
            "bicarbonato",
            "Bicarbonato de sódio",
            AISLE,
            Measure.KG,
            "0.08",
            "^BICARBONATO\\b",
            "CREME|DENTAL|LIMPEZA|MULTIUSO|LIMPADOR|SABAO|LIQUIDO|POTASSIO")
            .alsoKnownAs("bicarbonato"),
        BasicItem.of(
            "sal-grosso",
            "Sal grosso",
            AISLE,
            Measure.KG,
            "1",
            "^SAL\\b(?: [A-Z0-9]+){0,4} GROSSO\\b",
            "TEMPER[A-Z]*|TEMP|ALHO|ERVAS|HIMALAIA|HIMAL[A-Z]*|ROSA|MOEDOR|PIMENTA|CHIMICHURRI|LIMAO|DEFUMADO"
                    + "|AROMATIZADO|MARINHO MOEDOR|NEGRO|BANHO|IODADO MOEDOR|PARRILLA|PARRIL[A-Z]*|LIGHT"
                    + "|CHURRAS[A-Z]* TEMP|PIMENT|PIM|M SABOR|SACHET|SMART|SPICES|LEMON|PEPPER|CONDIMENTADO|AJI"
                    + "|MESHISAL|M S|CHEFF|DCHEFF|AJINOMOTO")
            .alsoKnownAs("sal para churrasco"),
        BasicItem.of(
            "vinagre-de-alcool",
            "Vinagre de álcool",
            AISLE,
            Measure.L,
            "0.75",
            "^VINAGRE\\b(?=.*\\b(?:ALCOOL|ALC|COLORIDO|CLARO|BRANCO DE ALCOOL)\\b)",
            "MACA|VINHO|ARROZ|BALSAMICO|LIMAO|ALHO|FRUTAS|AGRIN|LIMPEZA|TRIPLO|ERVAS|LARANJA|PIMENTA|MAMAO|HORTELA")
            .alsoKnownAs("vinagre"),
        BasicItem.of(
            "vinagre-de-maca",
            "Vinagre de maçã",
            AISLE,
            Measure.L,
            "0.75",
            "^VINAGRE\\b(?=.*\\bMACA\\b)",
            "ORGANICO|ORG|CAPSULAS?|GOMA|MEL|BALSAMICO|CANELA|NATURAL FERM|GOMAS|VIVO|NAO FILTRADO|MAE|DOG"
                    + "|GENGIBRE|ERVAS|LIMPEZA|VINACORPUS|ALCOOL|CONDIMENTADO"),
        BasicItem.of(
            "azeite-extravirgem",
            "Azeite de oliva extravirgem",
            AISLE,
            Measure.L,
            "0.5",
            "^AZEITE\\b(?=.*\\b(?:EXTRA|EXT|EV|E V|EXTRAVIRGEM|EX)\\b)",
            "DENDE|TRUFA[A-Z]*|LIMAO|ALHO|ALECRIM|PIMENTA|MANJERICAO|ORGANICO|ORG|SPRAY|COMPOSTO|MISTO|ABACATE"
                    + "|COCO|AROMATIZADO|AROM|BLEND COM|ERVAS|MANJ|SACHE|LATA 5L|FUMEIRO|DEFUMADO|KIT|PALMA"
                    + "|BACALHAU|LARANJA|OREGANO")
            .alsoKnownAs("azeite", "azeite de oliva", "azeite extra virgem"),
        BasicItem.of(
            "maionese",
            "Maionese tradicional",
            AISLE,
            Measure.KG,
            "0.5",
            "^(?:MAIONESE|MAION|MAIO)\\b",
            "LIGHT|ZERO|VEG[A-Z]*|LIMAO|ALHO|BACON|CHURRASCO|AZEITONA|AZEITE|ERVAS|DEFUMADA|DEFUMADO|TEMPERADA"
                    + "|TEMP|PICANTE|PIMENTA|BALDE|SACHE|SACHES|CEBOLA|OVOS CAIPIRAS|QUEIJO|VERDE|TRUFA[A-Z]*"
                    + "|WASABI|CHIPOTLE|SUPREME|KETCHUP|PARMESAO|OLIVA|LIM|CASEIRA|GOURMET|CHEDDAR|MILHO|JAPONESA"
                    + "|KENKO|GLUTEN|BISNAGA PLASTICA|PESTO|MOSTARDA|BARBECUE|BATATA|LANCHE|SALADA|ORGANICA|PICLES"
                    + "|SOJA|AQUAFABA|MAYO|TARTARO|ABACATE|MEL|TERIYAKI|SABORES|SWEET|BIG MAC|APIMENTADA|AIOLI"
                    + "|LEGUMES|SALSA|FRANGO|CEBOLINHA|SRIRACHA|SCH|" + READY_MEALS)
            .alsoKnownAs("hellmanns"),
        BasicItem.of(
            "ketchup",
            "Ketchup tradicional",
            AISLE,
            Measure.KG,
            "0.4",
            "^(?:KETCHUP|CATCHUP|KET|KETC|CATCH)\\b",
            "PICANTE|PIC|PIMENTA|ZERO|LIGHT|DIET|SACHE|SACHES|BACON|DEFUMADO|DEFUM|BARBECUE|GOIABADA|CEBOLA|ALHO"
                    + "|GALAO|BALDE|BAG|ORGANICO|ORG|KIDS|MOSTARDA|SRIRACHA|JALAPENO|PICLES|MAIONESE|HOT|GOIABA"
                    + "|SACH|BILLY JACK|CURRY|APIMENTADO|TOMATE E|ERVAS|GOURMET|MANGA|CHIPOTLE|TRUFA[A-Z]*|ACUCAR"
                    + "|VEG[A-Z]*|KIT|AZEITONA|BBQ|SUAVE|SCH|MEL|SABORES")
            .alsoKnownAs("catchup"),
        BasicItem.of(
            "mostarda",
            "Mostarda amarela",
            AISLE,
            Measure.KG,
            "0.2",
            "^MOST(?:ARDA)?\\b",
            "DIJON|MEL|ESCURA|PRETA|GRAOS?|FOLHA|ANCIENNE|SACHE|SACHES|PO|VERDE|MACO|HIDROPONICA|HIDROP[A-Z]*"
                    + "|ZERO|GALAO|BALDE|PICANTE|EXTRA FORTE|FORTE|ESTRAGAO|KETCHUP|BARBECUE|CERVEJA|ALHO"
                    + "|MOLHO SALADA|ORGANICA|HONEY|GOURMET|KIT|ANTIGA|LIGHT|DEFUMADA|MAIONESE|SEMENTE|MOIDA|MIX"
                    + "|FRANCESA|UNIDADE|RAIZ FORTE|MARACUJA|TRUFA[A-Z]*|BROWN|COM PIMENTA|ESCU|RUSTICA|MAILLE|SCH"
                    + "|BILLY"),
        BasicItem.of(
            "molho-de-tomate",
            "Molho de tomate",
            AISLE,
            Measure.KG,
            "0.3",
            "^(?:MOLHO|MOL)\\b(?: [A-Z0-9]+){0,3} (?:TOMATE|TOM)\\b|^(?:MOLHO|MOL) (?:FUGINI|POMAROLA|QUERO"
                    + "|TARANTELLA|PREDILECTA|OLE|PRAMESA|SALSARETTI|HEINZ|ELEFANTE"
                    + "|PALISTINHA)\\b(?=.*\\b(?:TRAD[A-Z]*|SACHE|SC|REFOGADO)\\b)",
            "SALADA|PICANTE|PIMENTA|PESTO|BOLONHESA|BOLONHES|BOLO|BRANCO|QUEIJO|INGLES|SHOYU|BARBECUE|ORGANICO"
                    + "|PIZZA|AZEITONA|CARNE|CALABRESA|DESIDRATADO|PO|ARRABIATA|ARRABBIATA|SUGO|VIDRO|BARILLA"
                    + "|PASSATA|LATA|FILETTO|ZERO|PARMIGIANA|FUNGHI|CHURRASCO|ALHO|BACON|SOJA|MADEIRA|OSTRA|CAESAR"
                    + "|ROSE|ITALIANO|AGRIDOCE|TARTARO|TARE|MOSTARDA|VINAGRETE|VERDE|CHIMICHURRI|LIMAO|CEBOLA"
                    + "|HOT DOG|CURRY|FRANGO|PIMENT[A-Z]*|SRIRACHA|SWEET|CHILLI|TERIYAKI|RICOTA|LASANHA|MEXICANO"
                    + "|GOURMET|CEREJA|CALABRES|POMODORO|PEDACOS|NAPOLITANO|CASEIRO ITALIANO|STROGONOFF|4 QUEIJOS"
                    + "|BECHAMEL|PARMEGIANA|PARMEG[A-Z]*|AZEITONAS?|ZAROTTI|PEPERONCINO|YAKISSOB[A-Z]*|"
                    + READY_MEALS)
            .alsoKnownAs("molho pronto", "molho de macarrão"),
        BasicItem.of(
            "extrato-de-tomate",
            "Extrato de tomate",
            AISLE,
            Measure.KG,
            "0.3",
            "^EXTRATO\\b(?=.*\\b(?:TOMATE|TOM)\\b)|^EXTRATO (?:ELEFANTE|POMAROLA|QUERO|FUGINI|PREDILECTA|OLE"
                    + "|XAVANTE|SALSARETTI|CAJAMAR|DAJUDA|TARANTELLA)\\b",
            "PROPOLIS|BAUNILHA|PIMENTA|TEMPERADO|ORGANICO|STROGONOFF|ALHO|CEBOLA|CEB|CARNE|KNORR|AJINOMOTO|PIZZA"
                    + "|PANELA|ERVAS|LOURO")
            .alsoKnownAs("massa de tomate", "elefante"),
        BasicItem.of(
            "passata-de-tomate",
            "Passata de tomate",
            AISLE,
            Measure.KG,
            "0.7",
            "^PASSATA\\b|^(?:MOLHO|POLPA)(?: DE)?(?: TOMATE)? PASSATA\\b",
            "ORGANICA|MANJERICAO|MANJ|CEBOLA|ALHO|TEMPERADA|AZEITONA|PIMENTA|AZEITE|BASILICO|PICANTE|APIMENTADA"
                    + "|CEB|MANJI|BASILIC|ORGANICO"),
        BasicItem.of(
            "shoyu",
            "Molho shoyu",
            AISLE,
            Measure.L,
            "0.15",
            "^(?:(?:MOLHO|MOL)(?: DE)?(?: [A-Z]+){0,2} )?SHOYU\\b|^MOLHO (?:DE )?SOJA\\b",
            "LIGHT|SACHE|SACHES|PREMIUM|ORGANICO|GENGIBRE|LIMAO|WASABI|AMENDOIM|GALAO|GLUTEN|COCO|CARNE|SODIO"
                    + "|PIMENTA|ZERO|TARE|PONZU|AMINO[A-Z]*|MEL|TERIYAKI|ESCURO|AGRIDOCE|SUAVE|PROTEINA"
                    + "|TRADICIONAL PREMIUM|TRUFADO|CULINARIO|BARBECUE|GRILL|GRELHADOS|GRELADOS|REFOGADOS|PICANTE|"
                    + READY_MEALS)
            .alsoKnownAs("shoyo", "molho de soja"),
        BasicItem.of(
            "molho-ingles",
            "Molho inglês",
            AISLE,
            Measure.L,
            "0.15",
            "^(?:MOLHO|MOL) INGLES\\b|^MOLHO(?: [A-Z]+){1,2} INGLES\\b",
            "GALAO|PICANTE|LIGHT|TONKATSU|ZERO|TEMPERO|KIT"),
        BasicItem.of(
            "molho-de-pimenta",
            "Molho de pimenta vermelha",
            AISLE,
            Measure.L,
            "0.15",
            "^(?:MOLHO|MOL)\\b(?: DE| [A-Z]+){0,2} (?:PIMENTA|PIM)\\b",
            "VERDE|JALAPENO|HABANERO|CHIPOTLE|BIQUINHO|DOCE|SWEET|MALAGUETA|TABASCO|ALHO|SRIRACHA|MEXICANA|DEDO"
                    + "|PREMIUM|GALAO|CARIBE|AMARELA|EXTRA|DEFUMADA|MCILHENNY|BHUT|CAROLINA|AGRIDOCE|MANGA|ABACAXI"
                    + "|CALABRESA|REINO|CAIPIRA|TOMATE|BARBECUE|MADEIRA|GOURMET|LIMAO|MARACUJA|SACHE|KETCHUP|THAI"
                    + "|CAYENNE|BOURBON|CERVEJA|BODE|CUMARI|MEL|GOTAS FORTES|KNORR|GOCHUJANG|CALABRES|DEFUMADO"
                    + "|MEXICANO|3ML|CX[0-9]*")
            .alsoKnownAs("pimenta", "pimenta em molho"),
        BasicItem.of(
            "milho-verde-em-lata",
            "Milho verde em conserva",
            AISLE,
            Measure.KG,
            "0.17",
            "^MILHO\\b(?: [A-Z0-9]+){0,2} VERDE\\b|^MILHO (?:QUERO|PREDILECTA|FUGINI|ODERICH|BONDUELLE|OLE"
                    + "|GOIAS VERDE)\\b",
            "ERVILHA|SELETA|CONGELADO|CONG|ESPIGA|BANDEJA|BDJ|IN NATURA|KG|PRECO|CREME|DUETO|DUETTO|PIPOCA"
                    + "|ORGANICO|VAPOR|2KG|UNIDADE|PALHA|SABOR|CURAU|PAMONHA|SORVETE|BALDE|1 7KG|1 8KG|MINI|MIX|DUO"
                    + "|CENOURA|SOPA|WATANABE|SUGUIMOTO|TREBESCHI|900G|900GBD|400GR?")
            .alsoKnownAs("milho em lata", "milho verde", "milho enlatado"),
        BasicItem.of(
            "ervilha-em-lata",
            "Ervilha em conserva",
            AISLE,
            Measure.KG,
            "0.17",
            "^ERVILHA\\b",
            "MILHO|SELETA|CONGELAD[AO]|CONG|SECA|PARTIDA|DUETO|TORTA|WASABI|FRESCA|ORGANICA|VAPOR|2KG|BALDE"
                    + "|PARTIDAS|PART|QUEBRADA|GRAO|CROCANTE|SNACK|CENOURA|INTEIRA|BANDEJA|SECAS|DAUCY CONG"
                    + "|DESIDRATADA|MIX|500G|500GR|KG|SOPA|CANADENSE|COM LEGUMES|GRANEL|TORRADA|LENTILHA|YOKI"
                    + "|CHINEZINHO|COMBRASIL|GRAMA|SEARA")
            .alsoKnownAs("ervilha", "ervilha em lata"),
        BasicItem.of(
            "azeitona-verde",
            "Azeitona verde com caroço",
            AISLE,
            Measure.KG,
            "0.2",
            "^AZEITONAS?\\b(?=.*\\b(?:VERDES?|VDE|V)\\b)",
            "PRETAS?|RECHE[A-Z]*|FATIAD[AO]S?|FAT|FATIAS|SEM CAROCO|S CAROCO|S CAR|S CARO|S CAROC|SEM|S|PIMENTA"
                    + "|PIMENTAO|TEMPER[A-Z]*|ALHO|GORDAL|BALDE|CHILENA|PASTA|PATE|MISTA|AZAPA|GRANEL|AMENDOA"
                    + "|QUEIJO|GREGA|KALAMATA|DESCAROCADAS?|PICADA|TOFFOLI|PITT|LIGHT|ORGANICA|CHUP|GIGANTE"
                    + "|GRAUDA 2KG|SCAROCO|SC|S C|LIMAO|LARANJA|RECH[A-Z]*|GRAN")
            .alsoKnownAs("azeitona"),
        BasicItem.of(
            "azeitona-sem-caroco",
            "Azeitona verde sem caroço",
            AISLE,
            Measure.KG,
            "0.16",
            "^AZEITONAS?\\b(?=.*\\b(?:VERDES?|VDE|V)\\b)(?=.*\\b(?:SEM CAROCO|S CAROCO|S CAR|S CARO|S CAROC"
                    + "|DESCAROCADAS?|SEM CARO[A-Z]*)\\b)",
            "PRETAS?|RECHE[A-Z]*|FATIAD[AO]S?|FAT|PIMENTA|PIMENTAO|TEMPER[A-Z]*|BALDE|PASTA|PATE|MISTA|QUEIJO")
            .alsoKnownAs("azeitona"),
        BasicItem.of(
            "palmito-de-pupunha",
            "Palmito de pupunha",
            AISLE,
            Measure.KG,
            "0.3",
            "^PALMITO\\b(?=.*\\b(?:PUPUNHA|PUP|PUPUN)\\b)",
            "ACAI|RODELAS?|ROD|PICADO|PICADINHO|PIC|ESPAGUETE|SPAGHETTI|LASANHA|FATIADO|BANDA|MACARRAO|1 8KG|PATE"
                    + "|ORGANICO|CARPACCIO|TALHARIM|IN NATURA|FRESCO|PENNE|ARROZ|SALADA|CUBOS|FATIAS|RECHEIO")
            .alsoKnownAs("palmito"),
        BasicItem.of(
            "sardinha-em-oleo",
            "Sardinha em óleo",
            AISLE,
            Measure.KG,
            "0.125",
            "^SARDINHAS?\\b",
            "TOMATE|TOM|MOLHO|MOL|LIMAO|AZEITE|CONG|CONGELAD[AO]|FRESCA|DEFUMAD[AO]|DEF|PICANTE|APIMENTAD[AO]"
                    + "|PIMENTA|PATE|FILE|FILES|LIGHT|AGUA|NATURAL|SALGADA|OLIVA|RALADA|KG|PRECO|ERVAS|ESCABECHE"
                    + "|INTEIRA|LIMPA|ESPALMADA|POUCH|EVISCERADA|ANCHOVADA|LAJE|BANDEJA|VERDADEIRA|PORTUGUESA|ISCAS")
            .alsoKnownAs("sardinha", "sardinha em lata"),
        BasicItem.of(
            "atum-ralado",
            "Atum ralado",
            AISLE,
            Measure.KG,
            "0.17",
            "^ATUM\\b(?=.*\\b(?:RALADO|RAL)\\b)",
            "TOMATE|TOM|LIMAO|DEFUMADO|PIMENTA|PATE|LIGHT|ERVAS|AZEITE|RACAO|GATOS?|AZEITONA|POUCH|SACHE|CEBOLA"
                    + "|MOLHO|1KG|CAT|BASE|HIBRIDO|BURGUESA")
            .alsoKnownAs("atum", "atum em lata"),
        BasicItem.of(
            "atum-solido",
            "Atum sólido",
            AISLE,
            Measure.KG,
            "0.17",
            "^ATUM\\b(?=.*\\b(?:SOLIDO|SOL|SOLID)\\b)",
            "TOMATE|TOM|LIMAO|DEFUMADO|DEF|PIMENTA|PATE|ERVAS|AZEITE|VIDRO|POUCH|SACHE|AZ|OLIVA|AZEITONA|CEBOLA"
                    + "|TEMPERADO")
            .alsoKnownAs("atum", "atum em pedaços"),
        BasicItem.of(
            "leite-condensado",
            "Leite condensado",
            AISLE,
            Measure.KG,
            "0.395",
            "^LEITE (?:COND|CONDENSADO|CONDENS|CONDEN)\\b|^LEITE(?: [A-Z]+){1,3} (?:CONDENSADO|COND)\\b"
                    + "|^LEITE MOCA\\b",
            "DESNATADO|DESN|LACTOSE|LACT|ZERO|LIGHT|COCO|COZIDO|CHOCOLATE|DOCE DE|FESTA|VEG[A-Z]*"
                    + "|SEMIDESNATADO SEM|BISNAGA|BISN|AMENDOIM|SOJA|5KG|2 5KG|MINI|SACHE|MOCINHA|BOLO|AMENDOAS"
                    + "|CREMOSO|DOCE|DIET|STEVIA|NUDE|UNIDADES")
            .alsoKnownAs("leite moça"),
        BasicItem.of(
            "creme-de-leite",
            "Creme de leite",
            AISLE,
            Measure.KG,
            "0.2",
            "^(?:CREME|CR) (?:DE )?(?:LEITE|LTE)\\b",
            "FRESCO|PASTEURIZADO|PAST|LACTOSE|LACT|LAC|LIGHT|ZERO|VEG[A-Z]*|SOJA|CHANTILLY|NATA|LATA|GARRAFA"
                    + "|CORPO|HIDRATANTE|MAOS|CULINARIO|1KG|1 01KG|AVEIA|COCO|AZEDO|BATIDO|QUEIJO|CEBOLA|DOCE|GFA"
                    + "|AMENDOAS|BISNAGA|REFRIGERADO|COALHADA")
            .alsoKnownAs("creme de leite de caixinha"),
        BasicItem.of(
            "leite-de-coco",
            "Leite de coco",
            AISLE,
            Measure.L,
            "0.2",
            "^LEITE (?:DE )?COCO\\b",
            "LIGHT|LEVE|PO|REDUZIDO|RED|CONDENSADO|ORGANICO|ORG|CAPILAR|HIDRATANTE|LACTOSE|VEG[A-Z]*|BARISTA|TEOR"
                    + "|ZERO|CORPORAL|SABONETE|BEBIDA"),
        BasicItem.of(
            "coco-ralado",
            "Coco ralado",
            AISLE,
            Measure.KG,
            "0.1",
            "^COCO\\b(?=.*\\b(?:RALADO|RAL)\\b)|^COCO(?: [A-Z]+){1,2} RALADO\\b",
            "CONGELADO|CONG|FRESCO|FLOCOS|FLOCADO|FITAS?|LAMINAS?|CHIPS|LIGHT|ORGANICO|QUEIMADO|GROSSO|LEITE COND"
                    + "|COCADA|BALA")
            .alsoKnownAs("coco"),
        BasicItem.of(
            "achocolatado-em-po",
            "Achocolatado em pó",
            AISLE,
            Measure.KG,
            "0.37",
            "^(?:ACHOCOLATADO|ACHOC|NESCAU|TODDY)\\b(?=.*\\b(?:[0-9]+(?:KG|G|GR|GRS)|PO|KG|G|GR)\\b)",
            "DIET|LIGHT|ZERO|LIQUIDO|LIQ|[0-9]+ML|ML|PRONTO|SACHE|CEREAL|BISCOITO|BISC|MAX|WHEY|BEBIDA|BEB|FIT"
                    + "|BALL|BARRA|DUO|SOLUVEL ORGANICO|ORGANICO|ACUCAR|PROTEIN|PROTEINA|COOKIES?|OVOMALTINE|FLOCOS"
                    + "|CROCANTE|VIT|CHOCOLATE|MORANGO|CARAMELO|CHURROS|LOWCUCAR|60|30|CAP")
            .alsoKnownAs("nescau", "toddy", "achocolatado"),
        BasicItem.of(
            "chocolate-em-po-50",
            "Chocolate em pó 50% cacau",
            AISLE,
            Measure.KG,
            "0.2",
            "^(?:CHOCOLATE|CHOC)\\b(?=.*\\bPO\\b)(?=.*\\b50\\b)",
            "BARRA|DIET|ZERO|100|70|32")
            .alsoKnownAs("chocolate em pó"),
        BasicItem.of(
            "cafe-soluvel",
            "Café solúvel",
            AISLE,
            Measure.KG,
            "0.1",
            "^(?:CAFE|NESCAFE)\\b(?=.*\\b(?:SOLUVEL|SOLUV|SOLU|SOL|INSTANTANEO)\\b)",
            "CAPPUCCINO|LEITE|DESC[A-Z]*|LIOFILIZADO|GOLD|CAPSULAS?|VANILLA|BAUNILHA|AVELA|CHOCOLATE|DOCE|SUMMER"
                    + "|MATINAL COM|CAPPUC|MILK|CAPUCC?INO|CHANTILLY|STARBUCKS|ORGANICO|LIOF|GOURMET|CARAMELO|MOCHA"
                    + "|SABOR|PREMIUM|3 EM 1|CREMOSO|ACHOC|SOLARES|ILLY")
            .alsoKnownAs("nescafé", "café instantâneo"),
        BasicItem.of(
            "leite-em-po",
            "Leite em pó integral",
            AISLE,
            Measure.KG,
            "0.4",
            "^LEITE(?: EM)? PO\\b|^LEITE(?: [A-Z]+){1,3} PO\\b|^LEITE NINHO\\b(?=.*\\b[0-9]+(?:G|GR|KG)\\b)",
            "DESNATADO|DESN|DESNAT|SEMI|LACTOSE|LACT|LAC|ZERO|FASES|FORTI|ORGANICO|CABRA|COMPOSTO|COMP|SOJA|COCO"
                    + "|INFANTIL|APTAMIL|NAN|NESTOGENO|1|3|5|CAFE|VEG[A-Z]*|PROTEINA|FASE|FIT|LEVINHO|A2|MOLICO"
                    + "|MAGRO|FIBRAS|DESN[A-Z]*|BISCOITO|FORT[A-Z]* MAIS|SUPRACAL|SENIOR|ADULTO|MILNUTRI|ESCOLAR"
                    + "|IDADE|CAPRILAT|SEMIDESNATADO")
            .alsoKnownAs("leite ninho", "leite em pó"),
        BasicItem.of(
            "farofa-pronta",
            "Farofa pronta",
            AISLE,
            Measure.KG,
            "0.4",
            "^FAROFA\\b|^FAROFA PRONTA\\b",
            "SOJA|BACON E OVOS|BANANA|VEG[A-Z]*|DOCE|ORGANICA|CASTANHA|GOURMET|PANKO|COUVE|NORDESTINA|DENDE|KG"
                    + "|GLUTEN|FIT|PROTEICA|MILHO|LOW|SORVETE|LIGHT|AZEITONA|PIMENTA|COSTELINHA|CARNE|SEKIAMA"
                    + "|SEMENTES|CASTANHAS|PARAENSE|FRANGO")
            .alsoKnownAs("farofa"),
        BasicItem.of(
            "macarrao-parafuso",
            "Macarrão parafuso",
            AISLE,
            Measure.KG,
            "0.5",
            "^(?:MACARRAO|MACAR|MAC|MASSA|MAS)\\b(?=.*\\b(?:PARAFUSO|PARAF|PARAFU|FUSILLI|FUSILI)\\b)",
            "INTEGRAL|INTEG|ARROZ|GLUTEN|GRAO|LENTILHA|LEGUMES|VEG[A-Z]*|COLORIDO|TRICOLORE|TRICOLOR|MOLHO"
                    + "|INSTANTANEO|CONGELAD[AO]|BARILLA|GRANO DURO|GRANO|DE CECCO|ESPINAFRE|MILHO|ITALIANO"
                    + "|PROTEIN[A-Z]*|CENOURA|MINI|ORGANIC[AO]|RUMMO|DIVELLA|PAGANINI|LA MOLISANA|KIDS|GD|FRESCA"
                    + "|GAROFALO|3 CORES|QUINOA|CASARAO|MARTINO|GRAGNANO|KONJAC|BET")
            .alsoKnownAs("macarrão", "massa parafuso", "fusilli"),
        BasicItem.of(
            "macarrao-penne",
            "Macarrão penne",
            AISLE,
            Measure.KG,
            "0.5",
            "^(?:MACARRAO|MACAR|MAC|MASSA|MAS)\\b(?=.*\\b(?:PENNE|PENE)\\b)",
            "INTEGRAL|INTEG|ARROZ|GLUTEN|GRAO|LENTILHA|LEGUMES|VEG[A-Z]*|COLORIDO|TRICOLORE|TRICOLOR|MOLHO"
                    + "|INSTANTANEO|CONGELAD[AO]|BARILLA|GRANO DURO|GRANO|DE CECCO|ESPINAFRE|MILHO|ITALIANO"
                    + "|PROTEIN[A-Z]*|CENOURA|MINI|ORGANIC[AO]|RUMMO|DIVELLA|PAGANINI|LA MOLISANA|KIDS|GD|FRESCA"
                    + "|GAROFALO|3 CORES|QUINOA|QUATRO|QUEIJOS|POMODORO|CASARAO|MARTINO|GRAGNANO|KONJAC|BETERABA"
                    + "|GABBANA|LIMONE|DURO")
            .alsoKnownAs("macarrão", "penne", "pena"),
        BasicItem.of(
            "macarrao-instantaneo",
            "Macarrão instantâneo",
            AISLE,
            Measure.KG,
            "0.085",
            "^(?:MACARRAO|MACAR|MAC|MASSA)\\b(?=.*\\b(?:INSTANTANEO|INSTANTANEA|INST|INSTANT|LAMEN|MIOJO"
                    + "|NISSIN)\\b)|^(?:LAMEN|MIOJO)\\b",
            "CUP|COPO|YAKISSOBA|YAKISOBA|UFO|CREMOSO|CREMOSA|TALHARIM|ESPAGUETE|COREANO|BULDAK|SAMYANG|HOT"
                    + "|INTEGRAL|KIDS|LIGHT|POTE|ZERO|NONGSHIM|SHIN|TURMA|RAMEN|GOURMET|PREMIUM|TORTA|MILK|BOWL"
                    + "|500G|500GR|3 MIN|PICANTE|CUPNOODLES|CUP NOODLES|JIN|OTTOGI|VEG[A-Z]*|PACK|CREMOS[A-Z]*"
                    + "|SEMOLA|PEITO DE FRANGO|FUSILLI")
            .alsoKnownAs("miojo", "lámen", "macarrão nissin"),
        BasicItem.of(
            "massa-para-lasanha",
            "Massa para lasanha",
            AISLE,
            Measure.KG,
            "0.5",
            "^(?:MACARRAO|MACAR|MAC|MASSA|MAS)\\b(?=.*\\b(?:LASANHA|LASAGNE|LASAGNA|LAS)\\b)",
            "GLUTEN|INTEGRAL|MOLHO|CONGELADA|BOLONHESA|FRESCA|FRESC|ARROZ|PALMITO|BARILLA|ESPINAFRE|QUEIJO"
                    + "|PRESUNTO|FRANGO|GRANO|GRAO|DE CECCO|VERDE|RANA|PAGANINI|CASARAO|MOLISANA")
            .alsoKnownAs("lasanha", "macarrão para lasanha"),
        BasicItem.of(
            "caldo-de-galinha",
            "Caldo de galinha",
            AISLE,
            Measure.KG,
            "0.057",
            "^CALDOS?\\b(?=.*\\b(?:GALINHA|GAL|GALINHA CAIPIRA)\\b)",
            "PO|LIQUIDO|LIQ|ZERO|LIGHT|SACHE|NATURAL|CAIPIRA|ORGANICO|POTE|1KG|1 01KG|VONO|GEL|SODIO|CASEIRO"
                    + "|BALANCE|EQUILIBRIUM")
            .alsoKnownAs("caldo knorr", "tablete de caldo"),
        BasicItem.of(
            "caldo-de-carne",
            "Caldo de carne",
            AISLE,
            Measure.KG,
            "0.057",
            "^CALDOS?\\b(?=.*\\bCARNE\\b)",
            "PO|LIQUIDO|LIQ|ZERO|LIGHT|SACHE|NATURAL|ORGANICO|POTE|1KG|1 01KG|COSTELA|VONO|GEL|PICANHA|SODIO"
                    + "|CASEIRO|SECA|BALANCE|EQUILIBRIUM|DAVOZZI|TOMATE|PROFISSIONAL")
            .alsoKnownAs("caldo knorr", "tablete de caldo"),
        BasicItem.of(
            "tempero-alho-e-sal",
            "Tempero alho e sal",
            AISLE,
            Measure.KG,
            "0.3",
            "^(?:TEMPERO|TEMP|PASTA)\\b(?=.*\\bALHO\\b)(?=.*\\bSAL\\b)",
            "SEM SAL|S SAL|PIMENTA|CEBOLA|AZEITE|ERVAS|CHURRASCO|SAZON|SACHE|LIGHT|COMPLETO|SEM|S|SALSA|SALSINHA"
                    + "|ACAFRAO")
            .alsoKnownAs("alho e sal", "tempero pronto"),
        BasicItem.of(
            "colorau",
            "Colorau",
            AISLE,
            Measure.KG,
            "0.1",
            "\\b(?:COLORAU|COLORIFICO|COLORIF)\\b",
            "TEMPERO BAIANO|ORGANICO|PAPRICA|KIT")
            .alsoKnownAs("colorífico", "urucum"),
        BasicItem.of(
            "gelatina",
            "Gelatina em pó",
            AISLE,
            Measure.KG,
            "0.02",
            "^GELATINA\\b",
            "ZERO|DIET|LIGHT|INCOLOR|SEM SABOR|S SABOR|INC|FOLHA|POTE|PRONTA|GELEIA|COLAGENO|MOCOTO|CAPILAR|BALA"
                    + "|ANIMAL|VEGETAL|VEG|DOCE|AGAR|LACTEA|COPO|1KG|NEUTRA|CHEIRO|TUBO|FINI|UNIFLAVOR|PIRULITO"
                    + "|CREMOSA|SEM ACUCAR|S ACUCAR|S AC|SORTIDA|MOSAICO|LINEA|LOWCUCAR|STEVIA|PROBELLE|KOLENE"
                    + "|FIXAD[A-Z]*|CAP|BEIJOS|DENTADURAS|S SABO"),
        BasicItem.of(
            "mistura-para-bolo",
            "Mistura para bolo",
            AISLE,
            Measure.KG,
            "0.4",
            "^(?:MISTURA|MIST)\\b(?=.*\\bBOLO\\b)",
            "ZERO|DIET|GLUTEN|INTEGRAL|CANECA|LACTOSE|5KG|LOW CARB|VEG[A-Z]*|BROWNIE|CUPCAKE|PETIT|SACHE"
                    + "|PROTEIN[A-Z]*|FIT|GOURMET|POTE|COBERTURA|LAVA")
            .alsoKnownAs("massa pronta de bolo", "bolo de caixinha"),
        BasicItem.of(
            "adocante-liquido",
            "Adoçante líquido",
            AISLE,
            Measure.L,
            "0.1",
            "^(?:ADOCANTE|ADOC)\\b(?=.*\\b(?:[0-9]+ML|ML|LIQ|LIQUIDO)\\b)",
            "STEVIA|SUCRALOSE|SUCRALO|SUCRAL|XILITOL|ERITRITOL|ASPARTAME|PO|FORNO|SACHE|AGAVE|STEVITA|CULINARIO"
                    + "|LINEA|TAUMATINA|GOLD|LOWCUCAR|COLOR ANDINA|COLOR|ASPART|ZERO CAL SUCRA[A-Z]*|MAGRO|GUARDIAN"
                    + "|SOUL|MONK|STEV|SUCR|SUCRA|TRUVIA|SOSTEVIA|ERIT[A-Z]*|JAMINE|STEVINE")
            .alsoKnownAs("adoçante", "zero cal", "adocyl"),
        BasicItem.of(
            "paprica",
            "Páprica doce",
            AISLE,
            Measure.KG,
            "0.03",
            "\\bPAPRICA\\b(?=.*\\bDOCE\\b)",
            "PICANTE|DEFUMADA|DEF|SALG[A-Z]*|BATATA|CHIPS|MOLHO|KIT|AMENDOIM|SNACK")
            .alsoKnownAs("páprica"),
        BasicItem.of(
            "oregano",
            "Orégano",
            AISLE,
            Measure.KG,
            "0.01",
            "^(?:OREGANO|(?:CONDIMENTO|COND|TEMPERO|TEMP|ERVA)(?: [A-Z]+){0,2} OREGANO)\\b",
            "ORGANICO|KIT|AZEITE|MOLHO|SAL|MUDA|VASO|CHIMICHURRI|ALHO|FRESCO|OLEO|MACO|WATANABE|VERDII"),
        BasicItem.of(
            "pimenta-do-reino",
            "Pimenta-do-reino moída",
            AISLE,
            Measure.KG,
            "0.03",
            "\\bPIMENTA\\b(?: DO)? REINO\\b",
            "GRAO|GRAOS|GR|MOEDOR|BRANCA|ROSA|SAL|MOLHO|BATATA|CHIPS|KIT|REFIL MOEDOR|INTEIRA|GRA|CUMINHO|COMINHO"
                    + "|LIMAO|AZEITE|SALAME|QUEIJO|GRAUDA")
            .alsoKnownAs("pimenta do reino"),
        BasicItem.of(
            "mel",
            "Mel puro",
            AISLE,
            Measure.KG,
            "0.3",
            "^MEL\\b",
            "SILVESTRE COM|PROPOLIS|LIMAO|GENGIBRE|GLUCOSE|MELADO|SACHE|SACHES|COMPOSTO|AGRIAO|KARO|GUACO"
                    + "|BISC[A-Z]*|PAO|FAVO|MELAO|SABONETE|CHOCOLATE|TRUFA|CACAU|PIMENTA|MILHO|WHISKY|ENERG[A-Z]*"
                    + "|ORGANICO")
            .alsoKnownAs("mel de abelha"));

    private GroceryItems() {}
}
