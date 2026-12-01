package br.com.supermercados.prices.basicitem;

import static br.com.supermercados.prices.basicitem.SharedExclusions.PROCESSED_MEAT;
import static br.com.supermercados.prices.basicitem.SharedExclusions.READY_MEALS;

import java.util.List;

final class MeatItems {

    private static final String AISLE = "Açougue";

    static final List<BasicItem> ALL = List.of(
        BasicItem.of(
            "carne-moida",
            "Carne moída bovina",
            AISLE,
            Measure.KG,
            "0.5",
            "\\bMOID[AO]\\b",
            "VEGETAL|SOJA|PIMENTA|FRANGO|SUIN[OA]|PERU|CEVADA|CAFE|UVA|CANELA|COMINHO|ERVA|NOZ|PAPRICA|ALHO"
                    + "|OREGANO|CRAVO|GENGIBRE|AMENDOIM|CASTANHA|AMENDOA|COCO|SAL|LINHACA|ACUCAR|CACAU|QUEIJO|LEGUMES"
                    + "|PURE|BATATA|ARROZ|PROTEINA|PASTEL|EMPADA|COXINHA|PIZZA|CANELONE|PEITO|" + READY_MEALS)
            .alsoKnownAs("carne", "carne bovina moída", "guisado", "boi ralado"),
        BasicItem.of(
            "acem",
            "Acém",
            AISLE,
            Measure.KG,
            "1",
            "\\bACEM\\b",
            "PESCOCO|" + PROCESSED_MEAT)
            .alsoKnownAs("carne de acém"),
        BasicItem.of(
            "patinho",
            "Patinho",
            AISLE,
            Measure.KG,
            "1",
            "\\bPATINHO\\b",
            "BORRACHA|BRINQUEDO|PELUCIA|BANHO|FEIO|" + PROCESSED_MEAT)
            .alsoKnownAs("carne de patinho"),
        BasicItem.of(
            "coxao-mole",
            "Coxão mole",
            AISLE,
            Measure.KG,
            "1",
            "\\bCOXAO MOLE\\b",
            PROCESSED_MEAT)
            .alsoKnownAs("chã de dentro", "carne para bife"),
        BasicItem.of(
            "alcatra",
            "Alcatra",
            AISLE,
            Measure.KG,
            "1",
            "\\bALCATRA\\b",
            "PICANHA|MAMINHA|" + PROCESSED_MEAT),
        BasicItem.of(
            "musculo",
            "Músculo bovino",
            AISLE,
            Measure.KG,
            "1",
            "\\bMUSCULO\\b",
            "PALETA|" + PROCESSED_MEAT),
        BasicItem.of(
            "peito-de-frango",
            "Peito de frango",
            AISLE,
            Measure.KG,
            "1",
            "\\bPEITO\\b(?: [A-Z0-9]+){0,3} (?:FRANGO|FGO|FRG)\\b|\\bFILE DE PEITO\\b",
            "MACARRAO|"
                    + "FILEZINHO|SASSAMI|PASSARINHO|"
                    + "PERU|CHESTER|DEFUMAD[OA]|EMPANAD[OA]|TEMPERAD[OA]|NUGGETS?|DESFIAD[OA]|LEGUMES|RECHEAD[OA]"
                    + "|CONGELAD[OA] PRONTO|GRELHAD[OA]|ASSAD[OA]|FACIL|CERA|EMBUTIDO|COZ|ESPETINHO|MOIDO|CUBOS|TEMP"
                    + "|" + READY_MEALS)
            .alsoKnownAs("frango", "filé de frango", "filé de peito"),
        BasicItem.of(
            "coxa-e-sobrecoxa",
            "Coxa e sobrecoxa de frango",
            AISLE,
            Measure.KG,
            "1",
            "\\bSOBR?E?COXA\\b|\\bSOBECOXA\\b",
            "EMPANAD[OA]|ASSAD[OA]|DEFUMAD[OA]|PERU|PATO|CHIMICHURRI|TEMP|EMP|FACIL|" + READY_MEALS)
            .alsoKnownAs("coxa de frango", "sobrecoxa", "frango"),
        BasicItem.of(
            "contrafile",
            "Contrafilé",
            AISLE,
            Measure.KG,
            "1",
            "\\bCONTRA ?FILE\\b",
            "PICANHA|ESPETO|ESPETINHO|MAMINHA|EXECUTIVO|BATAT[A-Z]*|" + PROCESSED_MEAT)
            .alsoKnownAs("contra filé", "bife de contrafilé"),
        BasicItem.of(
            "fraldinha",
            "Fraldinha",
            AISLE,
            Measure.KG,
            "1",
            "\\bFRALDINHA\\b",
            "CALCA|BEBE|PANO|BOCA|KIT|BLEND|" + PROCESSED_MEAT)
            .alsoKnownAs("carne para churrasco"),
        BasicItem.of(
            "picanha",
            "Picanha bovina",
            AISLE,
            Measure.KG,
            "1",
            "^(?:1?CARNE|CORTES|BIFE)\\b.*\\bPICANHA\\b|^PICANHA\\b",
            "SAL|FAROFA|PRIME|WAGYU|ANGUS|ESPETO|ESPETINHO|BATATA|RUFFLES|PAO|ALCATRA|MOLHO|SNACK|AMENDOIM"
                    + "|TORCIDA|SALG[A-Z]*|MOLHO|QUEIJO|BURGER|BURG|HAMB[A-Z]*|FACA|LING|CALDO|RECHE[A-Z]*|COZIDA"
                    + "|DEF|" + PROCESSED_MEAT)
            .alsoKnownAs("carne para churrasco"),
        BasicItem.of(
            "coxao-duro",
            "Coxão duro",
            AISLE,
            Measure.KG,
            "1",
            "\\bCOXAO DURO\\b",
            "SECA|" + PROCESSED_MEAT)
            .alsoKnownAs("chã de fora"),
        BasicItem.of(
            "lagarto",
            "Lagarto bovino",
            AISLE,
            Measure.KG,
            "1",
            "\\bLAGARTO\\b",
            "BRINQUEDO|PELUCIA|RECHEADO|SECA|" + PROCESSED_MEAT)
            .alsoKnownAs("carne para assar"),
        BasicItem.of(
            "paleta-bovina",
            "Paleta bovina",
            AISLE,
            Measure.KG,
            "1",
            "^PALETA (?:BOV|BOVINA|KG|PRECO|RES|RESF)\\b|^(?:1?CARNE|CORTES|MIOLO|BOV|BIFE)\\b.*\\bPALETA\\b",
            "SUINA|SUI|CORDEIRO|SORVETE|MEXICANA|MUSCULO|MAQUIAGEM|SOMBRA|PINTURA|ACEM|PATA|PORCO|PRESUNTO|COPA"
                    + "|COZID[OA]|BACON|SECA|" + PROCESSED_MEAT)
            .alsoKnownAs("braço bovino", "pá bovina"),
        BasicItem.of(
            "costela-bovina",
            "Costela bovina",
            AISLE,
            Measure.KG,
            "1",
            "\\bCOSTELA\\b(?=.*\\b(?:BOV|BOVINA|BOI)\\b)|\\b(?:BOV|BOVINA|BOI)\\b(?=.*\\bCOSTELA\\b)"
                    + "|^COSTELA (?:JANELA|MINGA|RIPA|GAUCHA)\\b|^(?:CARNE )?COSTELA KG\\b",
            "COSTELINHA|PORCO|MOLHO|BARBECUE|BBQ|ASSADA|DESOSSADA|DESFIADA|PRE|BURGER|RECHE[A-Z]*|FAROFA|ANGUS|"
                    + PROCESSED_MEAT)
            .alsoKnownAs("costela de boi", "costela"),
        BasicItem.of(
            "figado-bovino",
            "Fígado bovino",
            AISLE,
            Measure.KG,
            "1",
            "\\bFIGADO\\b",
            "GALINHA|AVES?|PATE|PATO|PORCO|CAPSULAS?|FGO|FRG|OLEO|ALIMENTO|CAES|KORIN|AURORA|" + PROCESSED_MEAT)
            .alsoKnownAs("fígado de boi", "bife de fígado"),
        BasicItem.of(
            "carne-seca",
            "Carne seca",
            AISLE,
            Measure.KG,
            "0.5",
            "\\bCARNE SECA\\b|^(?:JERKED BEEF|CHARQUE)\\b|^CARNE (?:JERKED|CHARQUE)\\b"
                    + "|^CARNE(?: [A-Z0-9]+){1,2} (?:JERKED BEEF|CHARQUE)\\b",
            "DESFIAD[OA]|ESCONDIDINHO|PASTEL|COXINHA|BOLINHO|FAROFA|ABOBORA|MANDIOCA|AIPIM|PIZZA|RECHE[A-Z]*"
                    + "|CAMARAO|CUBOS|SNACK|PASTELAO|SUIN[OA]|FEIJAO|FEIJOADA|MASSA|TORTA|EMPANAD[OA]S?|COZID[OA]"
                    + "|PRONTA|REFEICAO|ARROZ|RISOTO|CALDO|DADINHO|KIBE|CAT|DOG|RAVIOLI|ROSTI|BATATA|REQUEIJAO"
                    + "|SPOLETO|MOLHO|PERNIL|" + READY_MEALS)
            .alsoKnownAs("charque", "jabá", "jerked beef", "carne de sol"),
        BasicItem.of(
            "frango-inteiro",
            "Frango inteiro",
            AISLE,
            Measure.KG,
            "1",
            "^(?:FRANGO|FGO|GALINHA)\\b(?: [A-Z0-9]+){0,3} INTEIR[OA]\\b|^FRANGO (?:RESF|RESFRIADO|CONG"
                    + "|CONGELADO)\\b(?!.*\\b(?:FILE|PEITO|ASA|COXA|SOBRECOXA|MOELA|SASSAMI|PASSARINHO|CORACAO"
                    + "|CORTES?|MEIO|DRUMET[A-Z]*|TULIPA)\\b)",
            "ASSAD[OA]|DEFUMAD[OA]|CAIPIRA|ORGANICO|KORIN|TEMP|TEMPERAD[OA]S?|EMPANAD[OA]S?|DESOSSADO|RECHEAD[OA]"
                    + "|PATE|CHESTER|FIESTA|PASSARINHO|FILE|PEITO|ASA|COXA|A PASS[A-Z]*|MARINAD[OA]|ISCAS?|CUBOS"
                    + "|GALINHA|ASSA|PADARIA|ERVAS|" + READY_MEALS)
            .alsoKnownAs("frango", "galinha", "galeto"),
        BasicItem.of(
            "frango-a-passarinho",
            "Frango a passarinho",
            AISLE,
            Measure.KG,
            "1",
            "\\bFRANGO\\b(?=.*\\bPASSARINHO\\b)|\\bFGO\\b(?=.*\\bPASSARINHO\\b)|^(?:CORTES? )?(?:A )?PASSARINHO\\b",
            "TEMP|TEMPERAD[OA]S?|EMPANAD[OA]S?|RACAO|MISTURA|ASSAD[OA]|MARINAD[OA]|PEITO|CAIPIRA|" + READY_MEALS)
            .alsoKnownAs("frango passarinho", "frango picado"),
        BasicItem.of(
            "asa-de-frango",
            "Asa de frango",
            AISLE,
            Measure.KG,
            "1",
            "^(?:(?:FRANGO|FGO|FRG|CORTES?|CARNE)(?: [A-Z]+){0,3} )?(?:ASA|ASAS|ASINHA)\\b",
            "COXINHAS?|MEIO|MEIO DA ASA|MEIO ASA|TULIPA|DRUMET[A-Z]*|ASSAD[OA]|TEMP|TEMPERAD[OA]S?|EMPANAD[OA]S?"
                    + "|APIMENTAD[OA]|HOT|BARBECUE|PERU|PATO|DELTA|AIR|MARINAD[OA]|CROCANTE|" + READY_MEALS)
            .alsoKnownAs("asinha de frango"),
        BasicItem.of(
            "coxinha-da-asa",
            "Coxinha da asa",
            AISLE,
            Measure.KG,
            "1",
            "\\bCOXINHAS?\\b(?: [A-Z]+){0,3} ASA\\b|^DRUMET[A-Z]*\\b",
            "ASSAD[OA]|TEMP|TEMPERAD[OA]S?|EMPANAD[OA]S?|APIMENTAD[OA]|BARBECUE|MARINAD[OA]|PATO|MOLHO|MOSTARDA"
                    + "|JALAPENO|AIR|ASSA|FRITO|PIMENTA|NABRASA|" + READY_MEALS)
            .alsoKnownAs("drumete", "coxinha de asa"),
        BasicItem.of(
            "tulipa-de-frango",
            "Meio da asa (tulipa)",
            AISLE,
            Measure.KG,
            "1",
            "\\b(?:MEIO|TULIPA)\\b(?: [A-Z]+){0,3} ASAS?\\b|\\bTULIPAS?\\b(?=.*\\b(?:FRANGO|FGO|FRG)\\b)"
                    + "|\\b(?:FRANGO|FGO|FRG)\\b(?=.*\\bTULIPAS?\\b)",
            "ASSAD[OA]|TEMP|TEMPERAD[OA]S?|EMPANAD[OA]S?|APIMENTAD[OA]|BARBECUE|TACA|COPO|COXINHA|MARINAD[OA]"
                    + "|TEMPEIRADA|SWEET|CHILLI|CHESTER|NABRASA|" + READY_MEALS)
            .alsoKnownAs("tulipa", "meio de asa"),
        BasicItem.of(
            "sassami",
            "Filezinho de frango (sassami)",
            AISLE,
            Measure.KG,
            "1",
            "\\bSASSAMI\\b|\\bFILEZINHO\\b(?=.*\\b(?:FRANGO|FGO|FRG|PEITO)\\b)",
            "TEMP|TEMPERAD[OA]S?|EMPANAD[OA]S?|MARINAD[OA]|GRELHAD[OA]|ASSAD[OA]|DEFUMAD[OA]|COZ|PERU|EMP"
                    + "|MILANESA|AIR|MULTIGRAOS|" + READY_MEALS)
            .alsoKnownAs("filezinho de frango", "filé sassami"),
        BasicItem.of(
            "coracao-de-frango",
            "Coração de frango",
            AISLE,
            Measure.KG,
            "1",
            "\\bCORACAO\\b(?=.*\\b(?:FRANGO|FGO|FRG)\\b)|\\b(?:FRANGO|FGO|FRG)\\b(?=.*\\bCORACAO\\b)"
                    + "|\\bCORACAOZINHO\\b",
            "TEMP|TEMPERAD[OA]S?|ESPETO|ESPETINHO|MARINAD[OA]|MOLHO|SHOYU|BRASA|NABRASA|" + READY_MEALS)
            .alsoKnownAs("coraçãozinho", "coração de galinha"),
        BasicItem.of(
            "moela-de-frango",
            "Moela de frango",
            AISLE,
            Measure.KG,
            "1",
            "\\bMOELAS?\\b",
            "TEMP|TEMPERAD[OA]S?|PATE|" + READY_MEALS)
            .alsoKnownAs("moela"),
        BasicItem.of(
            "bisteca-suina",
            "Bisteca suína",
            AISLE,
            Measure.KG,
            "1",
            "\\bBISTECA\\b",
            "BOV|BOVINA|BOI|TEMP|TEMPERAD[OA]S?|DEFUMAD[OA]|CORDEIRO|MARINAD[OA]|" + READY_MEALS)
            .alsoKnownAs("carrê suíno", "costeleta", "bisteca de porco"),
        BasicItem.of(
            "lombo-suino",
            "Lombo suíno",
            AISLE,
            Measure.KG,
            "1",
            "\\bLOMBO\\b",
            "BACALHAU|TEMP|TEMPER[A-Z]*|DEFUMAD[OA]|CANADENSE|RECHEAD[OA]|SALGAD[OA]|SALG|ATUM|SALMAO|BADEJO"
                    + "|PEIXE|COZ|ASSAD[OA]|FIL[EH][A-Z]*|LINGUICA|LING|MARINAD[OA]|FATIADO|FAT|FEIJOADA|POLACA"
                    + "|SAITHE|LINGUADO|CONDIMENTAD[OA]|PIZZA|CONGRIO|MACARRAO|NISSIN|MASSA|COPA|BARBECUE|MOLHO"
                    + "|CANAD[A-Z]*|CONDIM|DEFUM|ESPETO|PIRARUCU|CERATTI|EDER|BERNA|GOURMET|ASSA|" + READY_MEALS)
            .alsoKnownAs("lombo de porco", "carne de porco"),
        BasicItem.of(
            "pernil-suino",
            "Pernil suíno",
            AISLE,
            Measure.KG,
            "1",
            "\\bPERNIL\\b",
            "CORDEIRO|TEMP|TEMPER[A-Z]*|DEFUMAD[OA]|RECHEAD[OA]|ASSAD[OA]|DESFIAD[OA]|MARINAD[OA]|LINGUICA|LING"
                    + "|CONDIMENTAD[OA]|MOID[OA]|ESPETINHO|BACON|SALSICHA|SECA|BOLINHO|CURRY|LIINGUICA|NATALI[A-Z]*"
                    + "|ASSA|SALGADO|" + READY_MEALS)
            .alsoKnownAs("pernil de porco", "carne de porco"),
        BasicItem.of(
            "costelinha-suina",
            "Costelinha suína",
            AISLE,
            Measure.KG,
            "1",
            "\\bCOSTELINHA\\b|\\bCOSTELA\\b(?=.*\\b(?:SUIN[OA]|SUI|PORCO)\\b)|\\b(?:SUIN[OA]|SUI"
                    + "|PORCO)\\b(?=.*\\bCOSTELA\\b)",
            "TEMP|TEMPER[A-Z]*|DEFUMAD[OA]|DEF|SALGAD[OA]|SALG|BARBECUE|BBQ|MOLHO|ASSAD[OA]|LINGUICA|FEIJOADA"
                    + "|MARINAD[OA]|BOVINA|CONDIMENTAD[OA]|COZIDA|DESFIADA|TAMBAQUI|ACEM|FAROFA|BATATA|AMENDOIM"
                    + "|LIMAO|GOURMET|DEFU|REVEILLON|GRANFINO|CROCANTE|BARRIGA|PICANTE|BRASA|" + READY_MEALS)
            .alsoKnownAs("costela suína", "costela de porco", "carne de porco"),
        BasicItem.of(
            "linguica-toscana",
            "Linguiça toscana",
            AISLE,
            Measure.KG,
            "1",
            "\\b(?:LINGUICA|LING)\\b(?=.*\\bTOSC(?:ANA)?\\b)",
            "FRANGO|FGO|COZIDA|DEFUMADA|VEG[A-Z]*|APIMENTADA|PIMENTA|PIM|QUEIJO|COALHO|ALHO|BACON|PERNIL GOURMET"
                    + "|BIQUINHO|FINA|AZEITONA|PROVOLONE|HAMB[A-Z]*|CACHACA|CHIMICHURRI|CHIMI|LIMAO|MEL|COSTELA"
                    + "|CERVEJA|CEBOLA|GOURMET|CERATTI|ESPECIARIAS|EXECUTIVO|" + READY_MEALS)
            .alsoKnownAs("linguiça", "linguiça para churrasco"),
        BasicItem.of(
            "linguica-calabresa",
            "Linguiça calabresa",
            AISLE,
            Measure.KG,
            "1",
            "\\b(?:LINGUICA|LING)\\b(?=.*\\bCALAB(?:R|RESA|RE|RES)?\\b)|^CALABRESA\\b",
            "FRANGO|FGO|VEG[A-Z]*|FATIAD[OA]|CUBOS|RETA FATIADA|AURORA LIGHT|LIGHT|MIX|PIZZA|PIMENTA|PATE|MOIDA"
                    + "|VINAGRETE|SALSICHA|APIMENTADA|FAT|JUMIRIM|" + READY_MEALS)
            .alsoKnownAs("calabresa", "linguiça"),
        BasicItem.of(
            "salsicha",
            "Salsicha hot dog",
            AISLE,
            Measure.KG,
            "0.5",
            "^SALSICHAS?\\b",
            "LATA|VIENA|VIENNA|CONSERVA|FRANGO|FGO|PERU|VEG[A-Z]*|CHESTER|FRANKFURT|BOCK|ALEMA|GOURMET|MINI"
                    + "|APERITIVO|COQUETEL|SOJA|MOLHO|DEFUMADA|FRANK|SUIN[OA]|CHICKEN|QUEIJO|BRATWURST|WEISSWURST"
                    + "|WIENER|180G|300G|ANGLO|BORDON|JUMIRIM|VINAGRETE|BERNA|HANS|CERATTI|ELPOZO|PERNIL|ALHO|ERVAS"
                    + "|MIX|KALB[A-Z]*|SCH[A-Z]*|APERI[A-Z]*|EDER|SMOKED|BEEF|BOVINA|INCRIVEL|AIR|CHURRASCO|FRANKS"
                    + "|PRONTA|RACAO|KIT|LASANHA|SOPA|SABOR|SNACK")
            .alsoKnownAs("salsicha para cachorro quente"),
        BasicItem.of(
            "bacon",
            "Bacon",
            AISLE,
            Measure.KG,
            "1",
            "^BACON\\b|^TOUCINHO(?: [A-Z]+){0,2} DEFUMADO\\b",
            "FATIAD[OA]|FATIAS?|FAT|CUBOS?|CUBINHOS?|CUBINHO|GRANULADO|TEMPERO|BITS|CROCANTE|SNACK|PETISCO|FAROFA"
                    + "|VEG[A-Z]*|SALG[A-Z]*|PERU|BIFINHO|PATE|PRONTO|MIX|LOMBO|PO|TIRAS|EM CUBO|TABLETE|CALDO|OVOS"
                    + "|AMENDOIM|MOLHO|COZ|COZIDO")
            .alsoKnownAs("toucinho defumado"),
        BasicItem.of(
            "file-de-tilapia",
            "Filé de tilápia",
            AISLE,
            Measure.KG,
            "0.5",
            "\\bTILAPIA\\b(?=.*\\bFILES?\\b)|\\bFILES?\\b(?=.*\\bTILAPIA\\b)",
            "EMPANAD[OA]S?|TEMP|TEMPERAD[OA]S?|POSTA|ISCAS?|BURGER|RACAO|GRELHAD[OA]|DEFUMAD[OA]|EMP|LIMAO|"
                    + READY_MEALS)
            .alsoKnownAs("tilápia", "filé de peixe", "peixe"));

    private MeatItems() {}
}
