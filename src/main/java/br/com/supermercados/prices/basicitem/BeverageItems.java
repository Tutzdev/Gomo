package br.com.supermercados.prices.basicitem;

import java.util.List;

final class BeverageItems {

    private static final String AISLE = "Bebidas";

    static final List<BasicItem> ALL = List.of(
        BasicItem.of(
            "refrigerante",
            "Refrigerante 2 L",
            AISLE,
            Measure.L,
            "2",
            "^(?:REFRIGERANTE|REFRIG|REFRI|REFR)\\b|^(?:COCA COLA|GUARANA ANTARCTICA|GUARANA ANTARTICA|PEPSI|FANTA"
                    + "|SPRITE|SUKITA|KUAT)\\b(?=.*\\b[0-9]+ ?(?:L|LT|LTS|LITROS?)\\b)",
            "350ML|310ML|269ML|220ML|350|LATINHA|"
                    + "ZERO|ZE|DIET|LIGHT|BLACK|S AC|S ACUCA|S ACUCAR|SEM ACUCAR|LATA|LT|COPO|BALA|PIRULITO|XAROPE|GELATINA"
                    + "|PO|REFIL|SUCO|ENERGETICO|TONICA|AGUA|H2O|H2OH")
            .alsoKnownAs("refri", "refrigerante 2 litros", "guaraná", "refrigerante de cola"),
        BasicItem.of(
            "refrigerante-zero",
            "Refrigerante zero 2 L",
            AISLE,
            Measure.L,
            "2",
            "^(?:(?:REFRIGERANTE|REFRIG|REFRI|REFR)\\b|(?:COCA COLA|GUARANA ANTARCTICA|GUARANA ANTARTICA|PEPSI"
                    + "|FANTA|SPRITE|SUKITA|KUAT)\\b)(?=.*\\b(?:ZERO|ZE|DIET|S AC|S ACUCA|S ACUCAR|SEM ACUCAR|ZR"
                    + "|LIGHT|BLACK)\\b)(?=.*\\b(?:2|1 5|2 0|2L|2LT|1 5L|2 5L|3L|2 25L|1 5LT|2000ML|1500ML|3LT"
                    + "|2LTS)\\b)",
            "LATA|LT|COPO|BALA|XAROPE|PO|SUCO|ENERGETICO|TONICA|AGUA|H2O|H2OH|[2-6][0-9]{2}ML|PACK|KIT")
            .alsoKnownAs("refri zero", "coca zero", "refrigerante diet"),
        BasicItem.of(
            "refrigerante-lata",
            "Refrigerante em lata",
            AISLE,
            Measure.L,
            "0.35",
            "^(?:(?:REFRIGERANTE|REFRIG|REFRI|REFR)\\b|(?:COCA COLA|GUARANA ANTARCTICA|GUARANA ANTARTICA|PEPSI"
                    + "|FANTA|SPRITE|SUKITA|KUAT)\\b)(?=.*\\b(?:350ML|350|310ML|220ML|269ML|LATA|LATINHA)\\b)",
            "ZERO|ZE|DIET|LIGHT|BLACK|S AC|S ACUCA|S ACUCAR|SEM ACUCAR|ZR|COPO|XAROPE|PO|SUCO|ENERGETICO|TONICA"
                    + "|AGUA|H2O|H2OH|[12]L|600ML|IMPORTADO|MINI|CHERRY|VANILLA|DR PEPPER|GINGER|CAFE")
            .alsoKnownAs("refri lata", "refrigerante lata", "coca lata"),
        BasicItem.of(
            "agua-mineral",
            "Água mineral sem gás",
            AISLE,
            Measure.L,
            "1.5",
            "^AGUA (?:MIN|MINERAL|MINER)\\b|^AGUA (?:CRYSTAL|CRISTAL|MINALBA|BONAFONT|PETROPOLIS|SAO LOURENCO"
                    + "|LINDOYA|PUREZA VITAL|INGA|PRATA|PASSA QUATRO)\\b(?=.*\\b(?:S GAS|SEM GAS|S G)\\b)",
            "COM GAS|C GAS|C G|C GA|GASOSA|GASEIFICADA|GALAO 20L|20L|COPO|SABOR|SABORIZADA|LIMAO|COCO|COM GA"
                    + "|VIDRO|IMPORTADA|PERRIER|EVIAN|SAN PELLEGRINO|PANNA|20 L|KIDS|TONICA|LATA|GAS NATURAL"
                    + "|LEVEMENTE|MIRTILO|C GS|CG|ACQUA|VOSS|VASILHAME|GARRAFAO|RETORNAVEL|10L|FIJI|FRUTAS|MORANGO"
                    + "|EFFERVE|PELLEGRINNO|MACA")
            .alsoKnownAs("água", "água sem gás", "garrafa de água"),
        BasicItem.of(
            "agua-com-gas",
            "Água mineral com gás",
            AISLE,
            Measure.L,
            "1.5",
            "^AGUA\\b(?=.*\\b(?:COM GAS|C GAS|C GA|C G|COM GA|GASEIFICADA|GASOSA)\\b)",
            "SABOR|LIMAO|TONICA|VIDRO|IMPORTADA|PERRIER|SAN PELLEGRINO|COCO|LATA|SABORIZADA|SEM GAS|S GAS"
                    + "|PELLEGRINO|S PELLEGRINO|VOSS|FRUTAS|LARANJA|MACA|H2OH|MORANGO|HORTELA|GENGIBRE|EVIAN"
                    + "|TANGERINA|PASSION")
            .alsoKnownAs("água gasosa"),
        BasicItem.of(
            "agua-de-coco",
            "Água de coco",
            AISLE,
            Measure.L,
            "1",
            "^AGUA (?:DE )?(?:COCO|COC)\\b|^AGUA(?: [A-Z]+){1,2} COCO\\b",
            "PO|SABOR|MACA|ABACAXI|MELANCIA|GASEIFICADA|MARACUJA|IN NATURA|CAFE|ORGANICA|LIMAO|VERDE FRUTO"
                    + "|HIDRATANTE|PERFUME|CAPILAR|SABONETE|TANGERINA"),
        BasicItem.of(
            "suco-de-uva-integral",
            "Suco de uva integral",
            AISLE,
            Measure.L,
            "1.5",
            "^SUCO\\b(?=.*\\bUVA\\b)(?=.*\\b(?:INTEGRAL|INTEG|INT|100)\\b)",
            "BRANCA|BRANCO|MACA|LARANJA|ORGANICO|ORG|MIX|PO|CRANBERRY|ROMA|BCO|MIRTILO|AMORA|KIDS|200ML|CAIXINHA"
                    + "|GASEIFICADO|REPROCESSADO|ROSE|NECTAR|MISTO|ACAI|BETERRABA|JABUTICABA")
            .alsoKnownAs("suco de uva"),
        BasicItem.of(
            "suco-de-laranja-integral",
            "Suco de laranja integral",
            AISLE,
            Measure.L,
            "1",
            "^SUCO\\b(?=.*\\bLARANJA\\b)(?=.*\\b(?:INTEGRAL|INTEG|100|NATURAL|NATURAL ONE|PRATS)\\b)",
            "UVA|MACA|MANGA|ORGANICO|CENOURA|MIX|PO|ACEROLA|MAMAO|BETERRABA|MORANGO|KIDS|NECTAR|GENGIBRE|MARACUJA"
                    + "|MISTO|MANGO|LIMAO|REFRESCO|COUVE|VERDE|TANGERINA|ABACAXI|CAQUI|ABACAX")
            .alsoKnownAs("suco de laranja"),
        BasicItem.of(
            "suco-caixinha-uva",
            "Néctar de uva de caixinha",
            AISLE,
            Measure.L,
            "1",
            "^(?:SUCO|NECTAR|BEBIDA|BEB)\\b(?=.*\\bUVA\\b)(?=.*\\b(?:1L|1LT|1 L|1000ML|LITRO|1 LT|1LITRO)\\b)",
            "INTEGRAL|INTEG|INT|100|ZERO|LIGHT|ORGANICO|BRANCA|SOJA|CONCENTRADO|CONC|MACA|PO|MISTA GASEIF[A-Z]*"
                    + "|VIDRO|ALCOOLICA|GARRAFA|NATURAL ONE|AURORA|SALTON|GARIBALDI|LACTEA|GT|VEGETAL|ADES"
                    + "|GASEIF[A-Z]*|AMORA|ROMA|ENERG[A-Z]*|VINHO|TINTO|COQUETEL|MISTO|DIET|ACAI|CASA DE MADEIRA"
                    + "|CAMPO LARGO|REFRIGERANTE|FRAMB|ROSE|NOBRE|BRANCO|MORANGO")
            .alsoKnownAs("suco de caixinha", "suco de uva", "suco del valle", "néctar"),
        BasicItem.of(
            "suco-caixinha-pessego",
            "Néctar de pêssego de caixinha",
            AISLE,
            Measure.L,
            "1",
            "^(?:SUCO|NECTAR|BEBIDA|BEB)\\b(?=.*\\b(?:PESSEGO|PESS|PESSEG)\\b)(?=.*\\b(?:1L|1LT|1 L|1000ML|LITRO"
                    + "|1 LT|1LITRO)\\b)",
            "ZERO|LIGHT|SOJA|CONCENTRADO|CONC|PO|CHA|LACTEA|VEGETAL|ADES|GASEIF[A-Z]*|ENERG[A-Z]*|COQUETEL"
                    + "|INTEGRAL|DIET|MACA|100")
            .alsoKnownAs("suco de caixinha", "suco de pêssego", "néctar"),
        BasicItem.of(
            "suco-concentrado-caju",
            "Suco concentrado de caju",
            AISLE,
            Measure.L,
            "0.5",
            "^SUCO\\b(?=.*\\bCAJU\\b)(?=.*\\b(?:500ML|500|1L|1LT|CONC|CONCENTRADO|MAGUARY|DAFRUTA|JANDAIA"
                    + "|PALMEIRON|DA FRUTA|BELA ISCHIA)\\b)",
            "ZERO|LIGHT|NECTAR|PO|200ML|INTEGRAL|CAIXINHA|TP|GASEIF[A-Z]*|MISTO|DEL VALLE|ADOCADO|MACA|BEBER"
                    + "|SUFRESH|PPB|TIAL|YUMMY|TOPIC")
            .alsoKnownAs("suco de caju", "suco de garrafa", "suco maguary"),
        BasicItem.of(
            "suco-concentrado-maracuja",
            "Suco concentrado de maracujá",
            AISLE,
            Measure.L,
            "0.5",
            "^SUCO\\b(?=.*\\b(?:MARACUJA|MARAC|MARACUJ)\\b)(?=.*\\b(?:500ML|500|1L|1LT|CONC|CONCENTRADO|MAGUARY"
                    + "|DAFRUTA|JANDAIA|PALMEIRON|DA FRUTA|BELA ISCHIA)\\b)",
            "ZERO|LIGHT|NECTAR|PO|200ML|INTEGRAL|CAIXINHA|TP|GASEIF[A-Z]*|MISTO|DEL VALLE|ADOCADO|NATURAL ONE"
                    + "|MACA|MANGA|LARANJA|PRATS|CAQUI|PPB|SOJA|SHOOT|BEBER|TIAL")
            .alsoKnownAs("suco de maracujá", "suco de garrafa"),
        BasicItem.of(
            "refresco-em-po",
            "Suco em pó (refresco)",
            AISLE,
            Measure.KG,
            "0.02",
            "^(?:REFRESCO|SUCO EM PO|SUCO PO|REFR PO|TANG|PREPARADO SOLIDO)\\b",
            "CHA|DIET|ZERO|CLIGHT|LIGHT|GUARANA NATURAL|[0-9]+ML|[0-9]+L|1KG|LIQUIDO|LIQ|CAIXA|DISPLAY|FIT|LITRO"
                    + "|PRONTO|COPO|GARRAFA|240G|GOURMET|ACEROLA COM GUARANA")
            .alsoKnownAs("suco de saquinho", "tang", "suco em pó"),
        BasicItem.of(
            "cha-mate",
            "Chá-mate tostado a granel",
            AISLE,
            Measure.KG,
            "0.25",
            "^(?:CHA|MATE|ERVA)\\b(?=.*\\b(?:MATE|MATTE)\\b)(?=.*\\b(?:[1-9][0-9]{2}(?:G|GR)|500|250G|200G"
                    + "|100G)\\b)",
            "SACHES?|SAQUINHOS?|[0-9]+ML|[0-9]+L|LATA|COPO|GARRAFA|LIMAO|PESSEGO|SOLUVEL|CHIMARRAO|TERERE"
                    + "|NATURAL 1 5L|25|ZERO|LIQUIDO|PRONTO|ERVA MATE|LIM|PESS|INSTANTANEO|40G|MORANGO|PO SOLUVEL"
                    + "|MACA")
            .alsoKnownAs("mate leão", "chá mate", "matte"),
        BasicItem.of(
            "cha-de-camomila",
            "Chá de camomila em sachê",
            AISLE,
            Measure.UN,
            "10",
            "^CHA\\b(?=.*\\b(?:CAMOMILA|CAMOM|CAM)\\b)",
            "MEL|MACA|CIDREIRA|MARACUJA|ERVAS|ORGANICO|GRANEL|MIX|BABY|FUNCHO|HORTELA|LARANJA|LAVANDA|MISTO"
                    + "|ESPECIARIAS|LIMAO|MELISSA|BAUNILHA|FLORES KG|ML|RELAXA|MAR|FRUTAS")
            .alsoKnownAs("chá camomila", "chá"),
        BasicItem.of(
            "cha-de-erva-doce",
            "Chá de erva-doce em sachê",
            AISLE,
            Measure.UN,
            "10",
            "^CHA\\b(?=.*\\bERVA DOCE\\b)|^CHA\\b(?=.*\\b(?:ERV DOCE|E DOCE|ERVA D)\\b)",
            "CAMOMILA|MEL|MACA|CIDREIRA|MARACUJA|ORGANICO|GRANEL|MIX|FUNCHO|HORTELA|LARANJA|MISTO|ESPECIARIAS"
                    + "|LIMAO|MELISSA|ANIS")
            .alsoKnownAs("chá erva doce", "chá"),
        BasicItem.of(
            "bebida-de-soja",
            "Bebida de soja original",
            AISLE,
            Measure.L,
            "1",
            "^(?:BEBIDA|BEB|LEITE|ALIMENTO|ALIM)\\b(?=.*\\bSOJA\\b)(?=.*\\b(?:ORIGINAL|ORIG|NATURAL|TRADICIONAL"
                    + "|TRAD|NAT)\\b)|^ADES\\b(?=.*\\b(?:ORIGINAL|ORIG)\\b)",
            "ZERO|LIGHT|PO|UVA|MACA|CHOCOLATE|MORANGO|LARANJA|BAUNILHA|AVEIA|AMENDOA|COCO|200ML|PESSEGO"
                    + "|[0-9]+(?:G|GR)|ABACAXI|MANGA")
            .alsoKnownAs("leite de soja", "ades"),
        BasicItem.of(
            "achocolatado-pronto",
            "Achocolatado pronto de caixinha",
            AISLE,
            Measure.L,
            "0.2",
            "^(?:BEBIDA LACTEA|BEB LACTEA|BEB LACT|BEBIDA|BEB|ACHOCOLATADO|ACHOC|LEITE)\\b(?=.*\\b(?:TODDYNHO"
                    + "|CHOCOLATE|CHOC|ACHOCOLATADO|NESCAU|CHOCOMILK|PIRAKIDS|CHOCO|ITALAKINHO|GLUB"
                    + "|CHOCOLATTO)\\b)(?=.*\\b(?:180ML|200ML|190ML|200|180|1L)\\b)",
            "WHEY|PROTEIN[A-Z]*|ZERO|LACTOSE|LAC|PO|MORANGO|BAUNILHA|BRANCO|COOKIES?|SOJA|FERMENTADA|IOGURTE"
                    + "|LIGHT|AVELA|CARAMELO|CAFE|CAPPUCCINO|YOPRO|[0-9]+(?:G|GR)|VEG[A-Z]*|AVEIA|AMENDOA|15G|23G"
                    + "|25G|AMENDOIM|SHAKE|FIT|LEVE|VITAMINA|BANANA|PRALINE|DIET|NATIVE|ORGANICO|MAX"
                    + "|INTEGRAL PIRAKIDS|CRESCER|ZER")
            .alsoKnownAs("toddynho", "achocolatado de caixinha", "nescau pronto"),
        BasicItem.of(
            "energetico",
            "Energético",
            AISLE,
            Measure.L,
            "0.473",
            "^(?:BEBIDA |BEB )?(?:ENERGETIC[OA]|ENERG|ENERGET)\\b|^(?:RED BULL|MONSTER|REPOSITOR (?:RED BULL"
                    + "|MONSTER|BALY|FUSION|TNT))\\b",
            "GEL|PO|BARRA|KIT|CAFE|CAPSULAS?|SHOT|GOMA|BALA|60ML|ZERO|S AC|SEM ACUCAR|S ACUCAR|SUGARFREE|SUGAR"
                    + "|DIET|LIGHT|ULTRA|VODKA|WHISKY|ZR")
            .alsoKnownAs("bebida energética", "red bull", "monster"),
        BasicItem.of(
            "isotonico",
            "Isotônico",
            AISLE,
            Measure.L,
            "0.5",
            "^(?:BEBIDA |BEB |REPOSITOR )?(?:ISOTONIC[OA]|ISOT|GATORADE|POWERADE)\\b",
            "PO|ZERO|PASTILHA|SACHE|KIT|GEL|CAPSULAS?")
            .alsoKnownAs("gatorade", "powerade"),
        BasicItem.of(
            "cerveja-lata",
            "Cerveja pilsen em lata",
            AISLE,
            Measure.L,
            "0.35",
            "^(?:CERVEJA|CERV)\\b(?=.*\\b(?:LATA|LT|350ML|269ML|473ML|LATAO|350|LAT|473|269)\\b)",
            "SEM ALCOOL|S ALCOOL|S ALC|ZERO|MALTE|PURO|IPA|WEISS|TRIGO|ESCURA|MALZBIER|LAGER|APA|STOUT|RED|ALE|LN"
                    + "|GARRAFA|LONG NECK|GFA|VIDRO|LIMAO|IMPORTADA|HEINEKEN|STELLA|CORONA|BUDWEISER|BUDW[A-Z]*"
                    + "|SPATEN|EISENBAHN|EISENB[A-Z]*|BADEN|COLORADO|BECKS|AMSTEL ULTRA|ULTRA|GLUTEN|LIGHT|BARRIL"
                    + "|PETRA|PATAGONIA|CAFE|PREMIUM|LAGUNITAS|GOOSE|BLUE MOON|THEREZOPOLIS|THEREZ[A-Z]*|LEFFE"
                    + "|HOEGAARDEN|ESTRELLA|DESPERADOS|SOL|ORIGINAL|MEL|GUINNESS|PAULANER|ERDINGER|BOHEMIA|BEATS"
                    + "|CERVEJARIA|KIT|VERMELHA|MICHELOB|TIGER|PERONI|WARSTEINER|BAVARIA PREMIUM|330ML|355ML|710ML"
                    + "|500ML|MALT|MULTIGRAOS|S A|S AL|MANGA|FRUTAS|RADLER|BLACK|PRETA|SEM GLUTEN|LN|IMPERIO GOLD"
                    + "|GOLD|IMPERIO ULTRA|0 0|00|HOCUS|CERPA|MANIACS")
            .alsoKnownAs("cerveja", "latinha de cerveja"),
        BasicItem.of(
            "cerveja-sem-alcool",
            "Cerveja sem álcool",
            AISLE,
            Measure.L,
            "0.35",
            "^(?:CERVEJA|CERV)\\b(?=.*\\b(?:SEM ALCOOL|S ALCOOL|S ALC|ZERO|S AL|0 0|SEM ALC)\\b)",
            "KIT|MALZBIER|LIMAO|IMPORTADA|ERDINGER|PAULANER|MEL|IPA|WEISS|BARRIL|GLUTEN|LONG NECK|LN|330ML|355ML"
                    + "|ESTRELLA GALICIA|CORONA")
            .alsoKnownAs("cerveja zero álcool"));

    private BeverageItems() {}
}
