package br.com.supermercados.prices.basicitem;

import static br.com.supermercados.prices.basicitem.SharedExclusions.READY_MEALS;

import java.util.List;

final class DairyItems {

    private static final String AISLE = "Frios e laticínios";

    static final List<BasicItem> ALL = List.of(
        BasicItem.of(
            "leite-integral",
            "Leite integral UHT",
            AISLE,
            Measure.L,
            "1",
            "^(?:LEITE|[0-9]LEITE)\\b(?: [A-Z0-9]+){0,4} INTEG(?:R|RA|RAL)?\\b",
            "PO|EM PO|INSTANTANEO|CONDENSADO|COND|FERMENTADO|COCO|AMENDOA|AVEIA|LACTOSE|SEM LACTOSE|BUFALA|CABRA"
                    + "|CAPRILAT|PASTEURIZADO|CREME|ACHOCOLATADO|CHOCOLATE|" + READY_MEALS)
            .alsoKnownAs("leite", "leite de caixinha", "leite longa vida"),
        BasicItem.of(
            "ovos-brancos",
            "Ovos brancos",
            AISLE,
            Measure.UN,
            "12",
            "^(?:OVOS?|[0-9]OVOS?)\\b",
            "PASCOA|PASC|CHOCOLATE|KINDER|LACTA|ARCOR|CODORNA|PASTEURIZADO|LIQUIDO|DESIDRATADO|PO|CAIPIRA"
                    + "|CAIPIRAS|VERM[A-Z]*|VEERM|HAPPY|ORGANICOS?|ORGANIC|COLHER|TRUFADO|RECHEADO|" + READY_MEALS)
            .alsoKnownAs("ovo", "ovos", "dúzia de ovos", "cartela de ovos"),
        BasicItem.of(
            "manteiga",
            "Manteiga com sal",
            AISLE,
            Measure.KG,
            "0.2",
            "^(?:MANTEIGA|[0-9]MANTEIGA)\\b",
            "SEM SAL|S SAL|S SA|S S|CACAU|KARITE|AMENDOIM|GHEE|GARRAFA|AROMA|VAGEM|FEIJAO|PIPOCA|CAPILAR|VEG"
                    + "|VEGETAL|VEGANA|CASTANHA|AVEIA|BUFALA|BUFULA|BLISTER|GORDURA|" + READY_MEALS),
        BasicItem.of(
            "margarina",
            "Margarina com sal",
            AISLE,
            Measure.KG,
            "0.5",
            "^(?:MARGARINA|[0-9]MARGARINA)\\b",
            "SEM SAL|S SAL|BALDE|LIGHT|LIQUIDA|FOLHADA|ERVAS|" + READY_MEALS)
            .alsoKnownAs("margarina cremosa"),
        BasicItem.of(
            "mucarela",
            "Muçarela",
            AISLE,
            Measure.KG,
            "1",
            "^(?:QUEIJO |QJO )?(?:MU[CS]+AREL+A|MOZZARELLA|MOZARELA|MUZZARELA)\\b",
            "BUFALA|BUFULA|BUFALO|LACTOSE|LACTO|LAC|LACFREE|MINI|LIGHT|FIT|VEG|VEGANA|VEGANO|VEGETAL|CASTANHA|CAJU|BOLINHA|NOZINHO|PALITO"
                    + "|PALITOS|TRANCA|CEREJA|PIZZA|PAO|PASTEL|ESFIHA|EMPANAD[OA]|RALAD[OA]|SALGADINHO|BATATA")
            .alsoKnownAs("mussarela", "muzzarela", "mozarela", "queijo", "queijo mussarela", "queijo muçarela"),
        BasicItem.of(
            "presunto",
            "Presunto cozido",
            AISLE,
            Measure.KG,
            "1",
            "^PRESUNTO\\b",
            "PARMA|CRU|SERRANO|DEFUMAD[OA]|ALEMAO|BEINSCHINKEN|ROYAL|ROYALE|GOURMET|MIGNON|MIGNONETO|MINGHONETO"
                    + "|FILE|PERU|CHESTER|ITALIANO|ITA|TENDER|SPECIALE|PIZZA|PAO|PASTEL|CROISSANT|ENROLADINHO|MISTO"
                    + "|QUEIJO")
            .alsoKnownAs("presunto fatiado"),
        BasicItem.of(
            "iogurte-natural",
            "Iogurte natural",
            AISLE,
            Measure.KG,
            "0.17",
            "^IOGURTE\\b(?: [A-Z0-9]+){0,4} NATURAL\\b",
            "GREGO|DESNATADO|ZERO|LIGHT|MEL|FRUTAS|CONFEITO|MORANGO|AMEIXA|COCO|LACFREE|LACTOSE|PROTEINA|SEMENTES"
                    + "|GRANOLA|POLPA|CALDA|MIX|BAUNILHA|VEGETAL|VEG|SKYR|KEFIR|FIT|BATIDO|LIQUIDO|LIQ|COLAGENO|TANGERINA"
                    + "|CENOURA|LARANJA")
            .alsoKnownAs("iogurte"),
        BasicItem.of(
            "leite-semidesnatado",
            "Leite semidesnatado UHT",
            AISLE,
            Measure.L,
            "1",
            "^[0-9]?LEITE\\b(?=.*\\b(?:SEMIDESNATADO|SEMIDESN|SEMIDE|SEMI|SEMIDES|SEMIDESNAT|S DESN"
                    + "|SEMI DESNATADO)\\b)(?=.*\\b(?:L|LT|[0-9]+(?:L|LT|ML)|LITRO|LV|UHT|VIDA)\\b)",
            "PO|CONDENSADO|COND|LACTOSE|LACT|LAC|ZERO|FERMENTADO|COCO|CABRA|ORGANICO|A2|PASTEURIZADO|SOJA|GRAMA"
                    + "|PROTEINA|FIBRAS|CALCIO|[0-9]+(?:G|GR)|LACFREE|BARRIGA|LEVE")
            .alsoKnownAs("leite semi"),
        BasicItem.of(
            "leite-desnatado",
            "Leite desnatado UHT",
            AISLE,
            Measure.L,
            "1",
            "^[0-9]?LEITE\\b(?=.*\\b(?:DESNATADO|DESN|DESNAT|DES|DESNA|DESNATAD)\\b)(?=.*\\b(?:L|LT|[0-9]+(?:L|LT"
                    + "|ML)|LITRO|LV|UHT|VIDA)\\b)",
            "SEMI|SEMIDES[A-Z]*|S DESN|PO|CONDENSADO|COND|LACTOSE|LACT|LAC|ZERO|FERMENTADO|COCO|CABRA|ORGANICO|A2"
                    + "|PASTEURIZADO|SOJA|PROTEINA|FIBRAS|CALCIO|[0-9]+(?:G|GR)|LACFREE|FERRO"),
        BasicItem.of(
            "leite-sem-lactose",
            "Leite sem lactose UHT",
            AISLE,
            Measure.L,
            "1",
            "^[0-9]?LEITE\\b(?=.*\\b(?:LACTOSE|LACT|LACTO|LACFREE|ZERO LAC|Z LAC|LAC)\\b)(?=.*\\b(?:L|LT"
                    + "|[0-9]+(?:L|LT|ML)|LITRO|LV|UHT|VIDA)\\b)",
            "PO|CONDENSADO|COND|CREME|FERMENTADO|COCO|CABRA|ORGANICO|A2|PASTEURIZADO|SOJA|PROTEINA|PROT|FIBRAS"
                    + "|[0-9]+(?:G|GR)|ACHOC[A-Z]*|CHOCOLATE|FRASCO|PIRACANJUBA WHEY|AMENDOAS?|AVEIA|BEBIDA|WHEY"
                    + "|A2A2")
            .alsoKnownAs("leite zero lactose"),
        BasicItem.of(
            "leite-fermentado",
            "Leite fermentado",
            AISLE,
            Measure.KG,
            "0.45",
            "^LEITE (?:FERMENTADO|FERM|FERMENT|FERMEN)\\b|^(?:YAKULT|CHAMYTO)\\b"
                    + "|^LEITE(?: [A-Z]+){1,2} (?:FERMENTADO|FERM)\\b",
            "ZERO|LIGHT|DESNATADO|MORANGO E|YAKULT 40|ACTIVIA|CAFE|MANHA|CEREAIS|AVEIA|AMEIXA|PESSEGO|VITAMINA"
                    + "|DANONINHO|CEREAL")
            .alsoKnownAs("yakult", "chamyto", "lactobacilos"),
        BasicItem.of(
            "iogurte-grego",
            "Iogurte grego tradicional",
            AISLE,
            Measure.KG,
            "0.1",
            "^(?:IOGURTE|IOG)\\b(?=.*\\bGREGO\\b)(?=.*\\b(?:TRADICIONAL|TRAD|TRADIC|NATURAL|ORIGINAL)\\b)",
            "ZERO|LIGHT|MORANGO|CALDA|FRUTAS|MEL|LIMAO|BAUNILHA|COCO|PROTEIN[A-Z]*|LACTOSE|DOCE|CHOCOLATE|CEREJA"
                    + "|MARACUJA|VERMELHAS|GOTAS|SEM|LAC|BEBER|LACFREE|DESNATADO|AMORA|GRANOLA|LIQUIDO|WHEY|LIQ|VEG"
                    + "|PRITEINA|ZR|FRUTA"),
        BasicItem.of(
            "iogurte-de-morango",
            "Iogurte de morango (bandeja)",
            AISLE,
            Measure.KG,
            "0.54",
            "^(?:IOGURTE|IOG)\\b(?=.*\\b(?:MORANGO|MOR|MORAN|MORANG|POLPA)\\b)(?=.*\\b(?:[45][0-9]{2}(?:G|GR))\\b)",
            "GREGO|ZERO|LIGHT|LIQUIDO|LIQ|GARRAFA|LACTOSE|LAC|PROTEIN[A-Z]*|NATURAL|COCO|MEL|SUISSE|SUICE|CEREAIS"
                    + "|ACTIVIA|WHEY|BEBER|PESSEGO|BANANA|PEDACOS|KEFIR|VITAMINA|AMEIXA|SKYR|DESN[A-Z]*|FIT|LACFREE"
                    + "|LACTIVE|PROBIO2|CORPUS|MIX|CHAMBINHO|PEDAC")
            .alsoKnownAs("iogurte", "iogurte bandeja", "danone"),
        BasicItem.of(
            "iogurte-liquido-morango",
            "Iogurte líquido de morango",
            AISLE,
            Measure.KG,
            "0.9",
            "^(?:IOGURTE|IOG)\\b(?=.*\\b(?:LIQUIDO|LIQ|BEBER|GARRAFA)\\b)(?=.*\\b(?:MORANGO|MOR|MORAN|MORANG)\\b)",
            "GREGO|ZERO|LIGHT|LACTOSE|LAC|LACFREE|PROTEIN[A-Z]*|WHEY|COCO|MEL|ACTIVIA|KEFIR|PESSEGO|BANANA"
                    + "|CEREAIS|AMORA|KIDS|AMEIXA|DESN[A-Z]*|BAUNILHA|MOLICO|YOPRO|VEGETAL")
            .alsoKnownAs("iogurte de garrafa", "iogurte", "danone"),
        BasicItem.of(
            "petit-suisse",
            "Petit suisse",
            AISLE,
            Measure.KG,
            "0.32",
            "\\b(?:PETIT|PETITE|PETIT) SUISSE\\b|^(?:IOG|IOGURTE|QUEIJO) PETIT\\b|\\bDANONINHO\\b|\\bCHAMBINHO\\b",
            "LIQUIDO|LIQ|GARRAFA|PARA LEVAR|BEBER|SORVETE|LACTOSE|POUCH|SACHE|PRA LEVAR|GATEAU|[0-9]+ML|ICE|LEVAR"
                    + "|ZERO|PALITO|CHOCOLATE|BRIE|CAMEMBERT|GARRAFINHA|BEBLACTEA|900G|165G|AVEIA|BISCOITO"
                    + "|FERMENTADO|FERMEN|510G")
            .alsoKnownAs("danoninho", "chambinho", "petit"),
        BasicItem.of(
            "requeijao",
            "Requeijão cremoso tradicional",
            AISLE,
            Measure.KG,
            "0.2",
            "^(?:REQUEIJAO|REQ|REQUEIJ)\\b",
            "LIGHT|LIGTH|ZERO|LACTOSE|LAC|LACFREE|LACT|CHEDDAR|CHED|CATUPIRY CULINARIO|CULINARIO|BISNAGA|BISN"
                    + "|CULIN|BALDE|MINAS|CORTE|BARRA|MARROM|RASPA|NORDESTE|MANTEIGA|ERVAS|AZEITONA|PARMESAO"
                    + "|GORGONZOLA|BUFALA|VEG[A-Z]*|SACHE|PROVOLONE|FIBRAS|PRATO|MUSSARELA|1 5KG|1 8KG"
                    + "|PROTEIN[A-Z]*|TEMPERO|ALHO|PALMITO|LGT|DEFUMADO|CEBOLA|MOCA|REQUEIJINHO|BROCOLIS|TABUA"
                    + "|QUEIJO|CREMELINO|LV|PURACHEDDAR|PROTEICO|LI|LIG|BSN")
            .alsoKnownAs("requeijão de copo", "catupiry"),
        BasicItem.of(
            "cream-cheese",
            "Cream cheese",
            AISLE,
            Measure.KG,
            "0.15",
            "^(?:(?:QUEIJO|QJO|QUE) )?CREAM CHEESE\\b|^CREAM CHEES[A-Z]*\\b|^QUEIJO CREAM\\b",
            "LIGHT|ZERO|LACTOSE|LAC|LACFREE|ERVAS|ALHO|SALMAO|MEL|VEG[A-Z]*|CEBOLA|BALDE|BISNAGA|BISN|TEMPERADO"
                    + "|PIMENTA|3 6KG|1 2KG|1 5KG|PATE|PALITO|GOIABA|TOMATE|CULINARIO|RICOTA|AMENDOA|CASTANHA"
                    + "|AZEITONA|BISC[A-Z]*|LGT|PISTACHE|LIGTH|LIGH|SQUEEZE"),
        BasicItem.of(
            "creme-de-ricota",
            "Creme de ricota",
            AISLE,
            Measure.KG,
            "0.2",
            "^(?:CREME|CR)(?: DE)? RICOTA\\b",
            "ZERO|LACTOSE|LAC|ERVAS|LIGHT|VEG[A-Z]*|TEMPERO|CENOURA|SALSA|AZEITONA|TOMATE|ALHO|FIT|PROTEINAS"
                    + "|PRESUNTO|GORGONZOLA|PERU|LEVE")
            .alsoKnownAs("ricota cremosa"),
        BasicItem.of(
            "ricota",
            "Ricota fresca",
            AISLE,
            Measure.KG,
            "0.4",
            "^(?:(?:QUEIJO|QJO) )?RICOTA\\b",
            "CREME|CREMOSA|TEMPERADA|TEMP|DEFUMADA|DEF|ZERO|LACTOSE|LAC|ERVAS|LIGHT|VEG[A-Z]*|BUFALA|RAVIOLI"
                    + "|MASSA|CONDIMENTADA|SECA|AZEITONA|TOMATE|RICOTTINA")
            .alsoKnownAs("queijo ricota"),
        BasicItem.of(
            "queijo-prato",
            "Queijo prato",
            AISLE,
            Measure.KG,
            "1",
            "^(?:QUEIJO|QJO) (?:TIPO )?PRATO\\b|^(?:QUEIJO|QJO)(?: [A-Z]+){1,2} PRATO\\b|^PRATO (?:FATIADO"
                    + "|ESFERICO|LANCHE)\\b",
            "LIGHT|ZERO|LACTOSE|LAC|LACFREE|LACTO|VEG[A-Z]*|BOLA|ESFERICO|PROCESSADO|BISC[A-Z]*|RALADO|COBOCO"
                    + "|PALITO|SNACK|REQUEIJAO|LGT|MINI")
            .alsoKnownAs("prato fatiado", "queijo"),
        BasicItem.of(
            "queijo-minas-frescal",
            "Queijo minas frescal",
            AISLE,
            Measure.KG,
            "0.5",
            "^(?:QUEIJO|QJO)\\b(?=.*\\b(?:FRESCAL|FRESC|FRESCA|FRESCO)\\b)(?!.*\\b(?:CABRA|BUFALA|RICOTA)\\b)"
                    + "|^(?:MINAS )?FRESCAL\\b",
            "LIGHT|ZERO|LACTOSE|LAC|LACFREE|VEG[A-Z]*|CABRA|BUFALA|RICOTA|SAL|PADRAO|MEIA CURA|SEM SAL|COALHO"
                    + "|PARMESAO|MUSSARELA|TOFU|LGT|TEMPER[A-Z]*|GORGONZOLA|MASCARPONE|BURRATA|ORGANICO|PROVOLONE"
                    + "|POLENGUINHO|DEFUMADO")
            .alsoKnownAs("queijo minas", "queijo branco", "frescal"),
        BasicItem.of(
            "queijo-minas-padrao",
            "Queijo minas padrão",
            AISLE,
            Measure.KG,
            "1",
            "^(?:QUEIJO|QJO)\\b(?=.*\\bMINAS\\b)(?=.*\\b(?:PADRAO|PADR|PAD|MEIA CURA)\\b)",
            "LIGHT|ZERO|LACTOSE|LAC|LACFREE|VEG[A-Z]*|CABRA|BUFALA|FRESCAL|GOIBADA|GOIABADA")
            .alsoKnownAs("queijo minas meia cura"),
        BasicItem.of(
            "queijo-coalho",
            "Queijo coalho",
            AISLE,
            Measure.KG,
            "0.4",
            "^(?:QUEIJO|QJO)(?: [A-Z]+){0,3} COALHO\\b",
            "ZERO|LACTOSE|LAC|OREGANO|LIGHT|MELACO|GOIABADA|BUFALA|CABRA|VEG[A-Z]*|CHIMICHURRI|RALADO|ERVAS"
                    + "|LACFREE|TEMPER[A-Z]*|PIMENTA|MOLHO|MANTEIGA|OREG|SALSA|CHEDDAR|BURGUER|DESIDRATADO|POP")
            .alsoKnownAs("queijo coalho espeto", "queijo para churrasco"),
        BasicItem.of(
            "queijo-parmesao-ralado",
            "Queijo parmesão ralado",
            AISLE,
            Measure.KG,
            "0.05",
            "^(?:QUEIJO|QJO|QUEIJ)\\b(?=.*\\b(?:RALADO|RAL)\\b)(?=.*\\b(?:PARMESAO|PARM|PARMES|PARMEZAO"
                    + "|PARMESA)\\b)|^(?:QUEIJO|QJO) (?:RALADO|RAL)\\b|^PARMESAO RALADO\\b",
            "GROSSO|MUSSARELA|MUCARELA|ZERO|LACTOSE|LAC|LIGHT|PROVOLONE|GORGONZOLA|MIX|VEG[A-Z]*|MISTO|4 QUEIJOS"
                    + "|MINAS|BUFALA|SUICO|PECORINO|GRANA|PREMIUM|FLOCOS|FLAKES|FRESCO|COALHO|CABRA|LASCAS|VULCANO"
                    + "|REINO|CURADO|CULINARIO|BAIXO|ZR|CANASTRA|RELIQUIA|RELIQU|ROMANO|SEGREDO")
            .alsoKnownAs("queijo ralado", "parmesão"),
        BasicItem.of(
            "mortadela",
            "Mortadela",
            AISLE,
            Measure.KG,
            "1",
            "^(?:MORTADELA|MORTAD|MORT)\\b",
            "FRANGO|FGO|PERU|CHESTER|LIGHT|BOLOGNA|BOLONHA|DEFUMADA|DEF|PISTACHE|PATE|AZEITONA|OURO|VEG[A-Z]*"
                    + "|ITALIANA|ITALIA|GOURMET|MIGNON|BOLOGNELLA|TRUFA[A-Z]*|APIMENTADA|SAND[A-Z]*|MINI|PIMENTA"
                    + "|BOLOG[A-Z]*|MARBA OURO|LEVE|BISTECA|ITAL|CUBOS|APERITIVO|DEFUMADO")
            .alsoKnownAs("mortadela fatiada"),
        BasicItem.of(
            "peito-de-peru",
            "Peito de peru",
            AISLE,
            Measure.KG,
            "1",
            "^(?:PEITO|PTO)(?: DE)? PERU\\b|^BLANQUET(?: DE)? PERU\\b",
            "CONGELADO|CONG|TEMP|TEMPERAD[OA]|RECHEAD[OA]|PATE|SAND[A-Z]*|NATURAL|INTEIRO|BLANQUET"
                    + "|SOLTISSIMO ZERO|TORRADA|PIZZA|ZERO|FIESTA|PAO|LASANHA|FAROFA|DAMASCO|RECH|BOLINHA|PLANT")
            .alsoKnownAs("peito de peru fatiado", "blanquet"),
        BasicItem.of(
            "salame",
            "Salame tipo italiano",
            AISLE,
            Measure.KG,
            "0.1",
            "^SALAME\\b(?=.*\\b(?:ITALIANO|ITAL|ITALI|ITA|ITALIAN)\\b)",
            "HAMBURGUES|HAMB|LIGHT|MILANO|PIMENTA|PEPERONI|PEPPERONI|SNACK|KIT|MINI|COPA|VEG[A-Z]*|ERVAS|PALITO"
                    + "|TRUFA[A-Z]*|FUET|DEFUMADO|VINHO|NERO|TEMPERADA|PROVOLONE")
            .alsoKnownAs("salaminho", "salame italiano"),
        BasicItem.of(
            "manteiga-sem-sal",
            "Manteiga sem sal",
            AISLE,
            Measure.KG,
            "0.2",
            "^[0-9]?MANTEIGA\\b(?=.*\\b(?:SEM SAL|S SAL|S SA|S S)\\b)",
            "CACAU|KARITE|AMENDOIM|GHEE|GARRAFA|AROMA|PIPOCA|CAPILAR|VEG[A-Z]*|CASTANHA|AVEIA|BUFALA|GORDURA"
                    + "|LACTOSE|LAC|ZERO|BLISTER|FOLHADOS|KIT|10G|MINI|CLARIFICADA|COCO|ORGANICA|PRESIDENT|LURPAK"
                    + "|ERVAS|ISIGNY|RELIQUIA"),
        BasicItem.of(
            "ovos-vermelhos",
            "Ovos vermelhos",
            AISLE,
            Measure.UN,
            "12",
            "^[0-9]?OVOS?\\b(?=.*\\b(?:VERM[A-Z]*|VEERM[A-Z]*)\\b)",
            "CAIPIRAS?|CAIP|CODORNA|ORGANICOS?|ORGANIC|HAPPY|LIVRES?|OMEGA|PASCOA|CHOCOLATE|JUMBO|FREE|SOLTAS|PO"
                    + "|DHA|OMEGA3|SELEN")
            .alsoKnownAs("ovo vermelho", "ovo"),
        BasicItem.of(
            "ovos-caipira",
            "Ovos caipira",
            AISLE,
            Measure.UN,
            "10",
            "^[0-9]?OVOS?\\b(?=.*\\b(?:CAIPIRAS?|CAIP|CAIPI|CAIPIR)\\b)",
            "ORGANICOS?|ORGANIC|CODORNA|MASSA|OMEGA")
            .alsoKnownAs("ovo caipira"),
        BasicItem.of(
            "ovos-de-codorna",
            "Ovos de codorna",
            AISLE,
            Measure.UN,
            "30",
            "^[0-9]?OVOS?\\b(?=.*\\bCODORNA\\b)|^CODORNA\\b",
            "CONSERVA|COZIDOS?|PRONTO|VIDRO|CARNE|DESCASCAD[OA]S?|SALMOURA|TEMPER[A-Z]*|BALDE|RACAO|POTE"
                    + "|[0-9]+(?:G|GR|KG)")
            .alsoKnownAs("ovinho de codorna"),
        BasicItem.of(
            "massa-de-pastel",
            "Massa de pastel",
            AISLE,
            Measure.KG,
            "0.5",
            "^(?:MASSA|MAS|MAS P)\\b(?=.*\\b(?:PASTEL|PAST|PASTEIS)\\b)",
            "GLUTEN|INTEGRAL|FORNO|ASSAR|AIR|FRYER|PO|MISTURA|SECA|QUEIJO|MINI|DOCE")
            .alsoKnownAs("massa para pastel", "pastel"),
        BasicItem.of(
            "massa-de-pizza",
            "Massa de pizza",
            AISLE,
            Measure.KG,
            "0.3",
            "^(?:(?:MASSA|MAS|MAS P|DISCO)\\b(?=.*\\bPIZZA\\b)|PIZZA MASSA\\b)",
            "GLUTEN|INTEGRAL|PO|MISTURA|MOLHO|QUEIJO|MUSSARELA|MINI|BROTO|CONGELADA RECH|COUVE|FARINHA|BROTINHO"
                    + "|COM CALABRESA|MANDIOCA|TOMATE|FRANGO|SECA|BATATA|LOW|ISOPOR|ZERO|ACUCAR")
            .alsoKnownAs("disco de pizza", "massa para pizza"));

    private DairyItems() {}
}
