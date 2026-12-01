package br.com.supermercados.prices.basicitem;

import java.util.List;

final class CleaningItems {

    private static final String AISLE = "Limpeza";

    static final List<BasicItem> ALL = List.of(
        BasicItem.of(
            "detergente",
            "Detergente líquido",
            AISLE,
            Measure.L,
            "0.5",
            "^(?:DETERGENTE|DETERG|DET)\\b",
            "PO|EM PO|MAQ|MAQUINA|LAVA LOUCAS|PASTILHAS?|TABLETES?|GEL|GELATINOSO|HARPIC|SANITARIO|BLOCO|ROUPAS?"
                    + "|DESINFETANTE|LIMPADOR|CONCENTRADO|CONC|PASTA")
            .alsoKnownAs("detergente de louça", "sabão de louça"),
        BasicItem.of(
            "sabao-em-po",
            "Sabão em pó",
            AISLE,
            Measure.KG,
            "1.6",
            "^SABAO\\b(?: EM)? PO\\b|^LAVA ROUPAS?\\b(?=.*\\b[0-9]+ ?(?:KG|G|GR)\\b)",
            "COCO|LIQUIDO|LIQ|ML|L|BARRA|PASTOSO|TIRA MANCHAS?|ALVEJANTE|AMACIANTE")
            .alsoKnownAs("sabão", "omo", "sabão em pó para roupa", "sabão para lavar roupa", "lava-roupas em pó"),
        BasicItem.of(
            "sabao-liquido",
            "Sabão líquido para roupas",
            AISLE,
            Measure.L,
            "3",
            "^(?:LAVA ?ROUPAS?|SABAO|SAB)\\b(?=.*\\b(?:LIQ|LIQUIDO|LIQUI|[0-9]+(?:L|ML|LT)|LITROS?)\\b)",
            "PO|BARRA|COCO|PASTA|PASTOSO|CONCENTRADO|CONC|DELICADAS|BEBE|INFANTIL|BABY|CAPSULAS?|AMACIANTE|PEDRA"
                    + "|TIRA|ALVEJANTE|INTIMO|INTIMAS?|GLICERINA|MAQUINA LOUCA|LOUCAS?|PRETAS|ROUPA PRETA|DILUIR"
                    + "|DILUA|P DILUIR|KG|CAFE|HIDRATANTE|ESPORTE|PETS?|JEANS|TENIS|ROUPAS PRETAS|ESCURAS|SPORT"
                    + "|[0-9]+(?:G|GR|KG)|MAOS|DILUICAO|FACIAL|PROBELLE|PALMOLIVE|SABOLIKO|QUEROSENE")
            .alsoKnownAs("lava-roupas líquido", "sabão líquido", "omo líquido"),
        BasicItem.of(
            "sabao-em-barra",
            "Sabão em barra",
            AISLE,
            Measure.KG,
            "0.9",
            "^(?:SABAO|SAB)\\b(?=.*\\b(?:BARRA|BARRAS|GLICERINADO|GLIC|GLICERINA|PEDRA|GLICER|NEUTRO"
                    + "|AZUL)\\b)(?!.*\\b(?:LIQUIDO|LIQ|PO)\\b)",
            "COCO|PASTOSO|PASTA|DESENGRAXANTE|TIRA MANCHAS?|INTIMO|[0-9]+(?:ML|L)|ML|GLICERINADO LIQ|GEL"
                    + "|DETERGENTE|MANCHA|ALVEJANTE|SAPONACEO|VANISH")
            .alsoKnownAs("sabão em pedra", "sabão ypê barra"),
        BasicItem.of(
            "sabao-de-coco",
            "Sabão de coco em barra",
            AISLE,
            Measure.KG,
            "0.2",
            "^(?:SABAO|SAB)\\b(?=.*\\bCOCO\\b)",
            "LIQUIDO|LIQ|PO|PASTOSO|PASTA|[0-9]+(?:ML|L|LT)|GEL|ML|DELICADAS|SABONETE")
            .alsoKnownAs("sabão de coco"),
        BasicItem.of(
            "amaciante",
            "Amaciante de roupas",
            AISLE,
            Measure.L,
            "2",
            "^(?:AMACIANTE|AMAC|AMACIAN)\\b",
            "CONCENTRADO|CONC|CONCENT[A-Z]*|CONCEN|CARNE|TEMPERO|FOLHAS?|LENCO|CABELO|CUTICULAS?|PELE|REFIL|POUCH"
                    + "|DOWNY|BEBE|BABY|COURO|PERFUME|SACHE|PARA CARNES?|P CARNES?|CARNES|MAGGI|KITANO|KNORR|SPRAY"
                    + "|500ML|1L|1LT|DILUIR")
            .alsoKnownAs("amaciante de roupa"),
        BasicItem.of(
            "amaciante-concentrado",
            "Amaciante concentrado",
            AISLE,
            Measure.L,
            "0.5",
            "^(?:AMACIANTE|AMAC|AMACIAN)\\b(?=.*\\b(?:CONCENTRADO|CONC|CONCENT[A-Z]*|CONCEN|DOWNY)\\b)",
            "CARNE|TEMPERO|REFIL|POUCH|BEBE|BABY|SACHE|CARNES|KIT|FOLHAS|DILUIR|SPRAY")
            .alsoKnownAs("downy"),
        BasicItem.of(
            "agua-sanitaria",
            "Água sanitária",
            AISLE,
            Measure.L,
            "2",
            "^(?:AGUA|AG) (?:SANITARIA|SANIT|SAN|SANI)\\b|^(?:QBOA|Q BOA|CANDIDA|KIBOA)\\b"
                    + "|^ALVEJANTE (?:SANITARIO|QBOA|Q BOA)\\b|^AGUA SANITARIA\\b",
            "GEL|PERFUMADA|PERF|ESPUMA|SPRAY|LAVANDA|FLORAL|PERFUME|LIMPADOR|COLORIDA|2 EM 1|SEM CLORO"
                    + "|DESINF[A-Z]*|DETERGENTE|VISCOSA|ALVEJANTE SEM")
            .alsoKnownAs("qboa", "candida", "cloro", "água sanitária"),
        BasicItem.of(
            "alvejante-sem-cloro",
            "Alvejante sem cloro",
            AISLE,
            Measure.L,
            "2",
            "^(?:ALVEJANTE|ALVEJ)\\b(?=.*\\b(?:SEM CLORO|S CLORO|S CLO|S CL|SEM CLO|S CLOR|S C)\\b)",
            "PO|VANISH|REFIL|GEL|[0-9]+(?:G|GR|KG)")
            .alsoKnownAs("alvejante", "tira-manchas líquido"),
        BasicItem.of(
            "tira-manchas",
            "Tira-manchas em pó",
            AISLE,
            Measure.KG,
            "0.4",
            "^(?:TIRA ?MANCHAS?|ALVEJANTE|TIRAMANCHAS?|ALVEJ)\\b(?=.*\\b(?:[0-9]+(?:G|GR|KG)|PO|KG)\\b)",
            "LIQUIDO|LIQ|[0-9]+(?:ML|L)|GEL|BARRA|SPRAY|CLORO|TAPETE|LENCO|SEM|S|CANETA")
            .alsoKnownAs("vanish", "tira manchas"),
        BasicItem.of(
            "desinfetante",
            "Desinfetante",
            AISLE,
            Measure.L,
            "1",
            "^(?:DESINFETANTE|DESINF|DESINFET)\\b",
            "AEROSSOL|AEROSOL|AERO|SPRAY|LENCO|GEL|PASTILHA|SANITARIO GEL|BACTERICIDA|LYSOFORM|LYSOL|PINHO SOL"
                    + "|PINHO|CONCENTRADO|CONC|VEJA|HARPIC|PATO|HORTIFRUTI|FRUTAS E|LEGUMES|VERDURAS|SALADA|PEDRA"
                    + "|REFIL|BLOCO|CAPSULAS?|SACHE|HOSPITALAR|CREOLINA|CLORO|BRUTO|PET|PETS|PO|CAES|AROMATIZANTE"
                    + "|[0-9]+(?:G|GR)|DESODORIZANTE|ADESIVO|VIM|SANITIZANTE|DILUIR|LIMPADOR|PODEROSO|MUSCULO|MR"
                    + "|SAMPACLEAN|SAMPA|HORTIFRUTICOLAS|ANTIMOFO")
            .alsoKnownAs("desinfetante de chão", "desinfetante lavanda"),
        BasicItem.of(
            "desinfetante-pinho",
            "Desinfetante de pinho",
            AISLE,
            Measure.L,
            "0.5",
            "^(?:DESINFETANTE|DESINF|DESINFET)\\b(?=.*\\bPINHO\\b)",
            "AEROSSOL|SPRAY|GEL|REFIL|LENCO|CONCENTRADO 20L|VIM|LYSOFORM")
            .alsoKnownAs("pinho sol", "pinho bril"),
        BasicItem.of(
            "limpador-multiuso",
            "Limpador multiuso",
            AISLE,
            Measure.L,
            "0.5",
            "^(?:LIMPADOR|LIMP|LIMPA|LIMPEZA|VEJA|MULTIUSO|LIMP M)\\b(?=.*\\b(?:MULTIUSO|MULTIUSOS|MULT|MULTI|M U"
                    + "|MULTI USO|USO)\\b)",
            "PANO|LENCO|ESPONJA|DESENG[A-Z]*|COZINHA|BANHEIRO|LIMO|VIDROS?|CREMOSO|SAPONACEO|REFIL|CLORO|ALCOOL"
                    + "|PERFUMADO|PERF|AEROSSOL|SPRAY GATILHO CLORO|ESPUMA|PISOS?|GEL|PO|CONCENTRADO|CONC|PASTA"
                    + "|ALUMINIO|INOX|OXI|ANTIBAC[A-Z]*|GATILHO|PULVERIZADOR|MAGICA|PULV|AUTOMOTIVO|WD|TIRA|GRANITO"
                    + "|VINAGRE|BICARBONATO|DESINFETANTE|KIT|SAPOLIO|ESCOVA|CIF|TAPETE|ANTIMOFO|MOFO|GORDURA"
                    + "|SUPER MAQ|LUVA|PEROXIDO|DILUIR|PERFUMES|MEN|VIDREX|SANITARIO|TABLETE")
            .alsoKnownAs("veja multiuso", "multiuso"),
        BasicItem.of(
            "limpador-perfumado",
            "Limpador perfumado",
            AISLE,
            Measure.L,
            "0.5",
            "^(?:LIMPADOR|LIMP|LIMPA)\\b(?=.*\\b(?:PERFUMADO|PERF|PERFUM|PERFUMES|CASA E PERFUME|CASA PERFUME"
                    + "|CASA PERF|PERFU|CASA PERFUM)\\b)",
            "REFIL|BANHEIRO|VIDROS?|SPRAY|CONCENTRADO|CONC|GEL|DESENG[A-Z]*|COZINHA|ALCOOL|PANO|LENCO|MULTIUSO"
                    + "|AROMATIZANTE|CLORO|MOVEIS|BLOCO|DILUIR|GATILHO|COALA")
            .alsoKnownAs("casa e perfume", "limpa perfumado"),
        BasicItem.of(
            "limpa-vidros",
            "Limpa-vidros",
            AISLE,
            Measure.L,
            "0.5",
            "^(?:LIMPADOR|LIMP|LIMPA|VEJA|VIDREX)\\b(?=.*\\b(?:VIDROS?|VIDREX|VID)\\b)",
            "PANO|LENCO|RODO|REFIL|BOX|MULTIUSO|MOP|PARABRISA|AUTOMOTIVO|ESPONJA|CERA|CARRO|AUTO|ALCOOL 5L|LUVA"
                    + "|ESCOVA|EMBACANTE|PROAUTO")
            .alsoKnownAs("limpa vidro", "vidrex"),
        BasicItem.of(
            "desengordurante",
            "Desengordurante de cozinha",
            AISLE,
            Measure.L,
            "0.5",
            "^(?:DESENGORDURANTE|DESENG|DESENGORD|DESENGORDUR)\\b|^(?:LIMPADOR|LIMP|VEJA"
                    + "|LIMPA)\\b(?=.*\\b(?:DESENGORDURANTE|DESENG|COZINHA|DESENGORD|COZ|COZIN)\\b)",
            "REFIL|PANO|LENCO|ESPUMA|BANHEIRO|FORNO|INOX|GEL|CREMOSO|PASTA|ESPONJA|AUTOMOTIVO|CHURRASQUEIRA|GRILL"
                    + "|PO|KIT|ALUMINIO|REF|5L|LUVA|PISO")
            .alsoKnownAs("veja cozinha", "tira gordura"),
        BasicItem.of(
            "limpador-banheiro",
            "Limpador de banheiro",
            AISLE,
            Measure.L,
            "0.5",
            "^(?:LIMPADOR|LIMP|VEJA|LIMPA)\\b(?=.*\\b(?:BANHEIRO|BANHEIROS|BANH|BANHEI|BANHE)\\b)|^VEJA X ?14\\b"
                    + "|^(?:LIMPADOR|LIMP)\\b(?=.*\\bX ?14\\b)",
            "REFIL|PANO|LENCO|GEL|PASTILHA|SANITARIO|ESPUMA|REF|CREMOSO|PEDRA|ESCOVA|LUVA|VASO|DESENTUPIDOR|BLOCO"
                    + "|LIMO")
            .alsoKnownAs("veja banheiro", "x14"),
        BasicItem.of(
            "limpa-limo",
            "Tira-limo com cloro",
            AISLE,
            Measure.L,
            "0.5",
            "^(?:LIMPA|TIRA|LIMPADOR|LIMP|REMOVEDOR)\\b(?=.*\\bLIMO\\b)",
            "REFIL|GEL|PEDRA|LIMOEIRO|REF|ALGAS|PISCINA|BANHEIRO 2")
            .alsoKnownAs("limpa limo", "tira limo", "cloro gel"),
        BasicItem.of(
            "lustra-moveis",
            "Lustra-móveis",
            AISLE,
            Measure.L,
            "0.2",
            "^LUSTRA\\b|^LUSTRADOR\\b",
            "OLEO|AEROSSOL|AEROSOL|SPRAY|PANO|FLANELA|500ML|PEROBA|CERA|5L")
            .alsoKnownAs("lustra móveis"),
        BasicItem.of(
            "alcool-46",
            "Álcool líquido 46%",
            AISLE,
            Measure.L,
            "1",
            "^(?:ALCOOL|ALC)\\b(?=.*\\b(?:46|46INPM|46 INPM|46 2|46GL)\\b)",
            "GEL|LENCO|SPRAY|AEROSSOL|70|LENCOS|[0-9]+(?:G|GR)|MAOS|PERFUMADO|EUCALIPTO|LAVANDA|5L|AEROSOL"
                    + "|LIMPEZA PERFUMADA|LIMAO|FLORAL|CITRUS|54|54GL")
            .alsoKnownAs("álcool", "álcool 46", "álcool de limpeza"),
        BasicItem.of(
            "alcool-em-gel",
            "Álcool em gel",
            AISLE,
            Measure.KG,
            "0.4",
            "^(?:ALCOOL|ALC)\\b(?=.*\\bGEL\\b)",
            "LENCO|ACENDEDOR|ACEND[A-Z]*|CHURRASQ[A-Z]*|CHURRASCO|SACHE|REFIL|RECHAUD|AROMA|INFANTIL|BOLSO|FOGO"
                    + "|BABY|PERFUMADO|HIDRATANTE ALOE|FOGOGEL")
            .alsoKnownAs("álcool gel"),
        BasicItem.of(
            "inseticida-aerossol",
            "Inseticida aerossol",
            AISLE,
            Measure.L,
            "0.38",
            "^(?:INSETICIDA|INSET|INSETIC)\\b(?=.*\\b(?:AEROSSOL|AEROSOL|AERO|MULTI|MULTINSETICIDA|SPRAY|MULT"
                    + "|[2-4][0-9]{2}ML|AER|AE)\\b)",
            "ELETRICO|ELET|LIQUIDO|LIQ|REFIL|PASTILHA|ESPIRAL|GEL|ISCA|REPELENTE|REPEL|PO|REF|JARDIM|CUPIM"
                    + "|PLANTAS|AUTOMATICO|TABLETE|ARMADILHA|CITRONELA|35ML|45ML|APARELHO|CUPINS|AGUA 2|SERINGA"
                    + "|CARRAPATO|PULGAS|AUTO")
            .alsoKnownAs("mata mosquito", "sbp", "raid", "baygon"),
        BasicItem.of(
            "pedra-sanitaria",
            "Pedra sanitária",
            AISLE,
            Measure.KG,
            "0.025",
            "^(?:PEDRA|DESODORIZADOR|DESOD|DESODOR|DESODORANTE|BLOCO|PASTILHA)\\b(?=.*\\b(?:SANITARI[AO]|SANIT"
                    + "|SAN|SANITAR)\\b)",
            "LIQUIDO|LIQ|GEL|ADESIVA|ADES[A-Z]*|CAIXA ACOPLADA|ACOPLADA|REFIL|APARELHO REF|[0-9]+ML|REF|DISCO"
                    + "|SPRAY|CX ACOPLADA|CX ACOP|ACOP|ESCOVA|POWER|ACOPL|CX")
            .alsoKnownAs("pedra de vaso", "desodorizador sanitário"),
        BasicItem.of(
            "esponja-de-louca",
            "Esponja de louça",
            AISLE,
            Measure.UN,
            "4",
            "^(?:ESPONJA|ESP)\\b(?=.*\\b(?:MULTIUSO|MULT|LOUCAS?|DUPLA|BRITE|LIMPPANO|BOMBRIL|BETTANIN|MULTI"
                    + "|COZINHA|LAVAR|LIMPEZA|ESFREBOM|CONDOR|ASSOLAN|LIMPANO|ALKLIN|YPE|MAXITEX|LIMPIX|LIMPATUDO"
                    + "|QLIMPA)\\b)",
            "ACO|BANHO|CORPO|MAQUIAGEM|MAGICA|INOX|VEGETAL|INFANTIL|REMOVE|MAKE|FACIAL|CARRO|BEBE|MELAMINA"
                    + "|MICROFIBRA|SALVA UNHAS UN|COM CABO|C CABO|DISPENSER|SUPORTE|LA DE ACO|BOLO|PIA|NAO RISCA"
                    + "|N RISCA|ANTIADERENTE|AUTOMOTIVA|DELICADA|CELULOSE|BANHEIRO|PELE|ESPIRAL|PLASTICA|TEFLON|KIT"
                    + "|LIMPEZA PESADA|DOURADA|FILINOX|ALUMINIO|MANCHAS")
            .alsoKnownAs("bucha", "esponja dupla face", "scotch brite", "esponja"),
        BasicItem.of(
            "la-de-aco",
            "Lã de aço",
            AISLE,
            Measure.KG,
            "0.05",
            "^(?:(?:LA|PALHA|ESPONJA|ESP|LAS)(?: DE)? ACO|BOMBRIL|ASSOLAN (?:C 8|60G))\\b",
            "INOX|N ?[012]\\b|NUMERO|PANO|LIMP[A-Z]*|MEDIA|GROSSA|FINA|AROMA|N 1|N 2|N 0|MULTIUSO|DETERGENTE"
                    + "|SANITARIA|ROLO|25G|ESPIRAL|GALVANIZADO|INOXIDAVEL|LUSTRO")
            .alsoKnownAs("bombril", "palha de aço", "assolan", "bom bril"),
        BasicItem.of(
            "saco-de-lixo-30",
            "Saco de lixo 30 L",
            AISLE,
            Measure.UN,
            "10",
            "^(?:SACO|SACOS|SC|SACOLA)\\b(?=.*\\bLIXO\\b)(?=.*\\b30 ?(?:L|LT|LTS|LITROS?)\\b)",
            "PIA|BANHEIRO|REFORCADO 100|BIODEG[A-Z]*|15L|50L|100L|ODOR|PERFUMADO|INFECTANTE|ALCA|FITA|50 L|100 L"
                    + "|15 L|KIT")
            .alsoKnownAs("saco de lixo"),
        BasicItem.of(
            "saco-de-lixo-50",
            "Saco de lixo 50 L",
            AISLE,
            Measure.UN,
            "10",
            "^(?:SACO|SACOS|SC|SACOLA)\\b(?=.*\\bLIXO\\b)(?=.*\\b50 ?(?:L|LT|LTS|LITROS?)\\b)",
            "PIA|BIODEG[A-Z]*|15L|30L|100L|ODOR|PERFUMADO|INFECTANTE|ALCA|FITA|30 L|100 L|15 L|KIT")
            .alsoKnownAs("saco de lixo"),
        BasicItem.of(
            "saco-de-lixo-100",
            "Saco de lixo 100 L",
            AISLE,
            Measure.UN,
            "5",
            "^(?:SACO|SACOS|SC|SACOLA)\\b(?=.*\\bLIXO\\b)(?=.*\\b100 ?(?:L|LT|LTS|LITROS?)\\b)",
            "PIA|BIODEG[A-Z]*|15L|30L|50L|ODOR|PERFUMADO|INFECTANTE|ALCA|FITA|30 L|50 L|15 L|KIT")
            .alsoKnownAs("saco de lixo"),
        BasicItem.of(
            "pano-de-chao",
            "Pano de chão",
            AISLE,
            Measure.UN,
            "1",
            "^(?:PANO (?:DE |P )?CHAO|SACO ALVEJADO|PANO ALVEJADO|SACO (?:DE )?CHAO|SACO ALV)\\b",
            "MICROFIBRA|ROLO|MOP|UMIDO|DESCARTAVEL|LENCO")
            .alsoKnownAs("saco alvejado", "pano de limpeza")
            .soldByThePiece(),
        BasicItem.of(
            "luva-de-limpeza",
            "Luva de limpeza (par)",
            AISLE,
            Measure.UN,
            "1",
            "^(?:LUVA|LUVAS)\\b(?=.*\\b(?:LATEX|MULTIUSO|LIMPEZA|MULT|AMARELA|FORRADA|SANRO|BETTANIN|LIMPPANO"
                    + "|BOMPACK|VOLK|MUCAMBO|MUC|DANNY|DESCARPACK)\\b)",
            "DESCARTAVEL|DESCARTAVEIS|CIRURGICA|PROCEDIMENTO|VINIL|NITRILICA|C 100|100|FORNO|TERMICA|MICROFIBRA"
                    + "|JARDIM|TRICOTADA|BOXE|SILICONE|COZINHA SILICONE|PLASTICA|CAIXA|50|TERMOPLASTICO|ESPUMA|PELO"
                    + "|C 10")
            .alsoKnownAs("luva de borracha", "luva de látex")
            .soldByThePiece(),
        BasicItem.of(
            "prendedor-de-roupa",
            "Prendedor de roupa",
            AISLE,
            Measure.UN,
            "12",
            "^(?:PRENDEDOR(?:ES)?|PREGADOR(?:ES)?)\\b(?=.*\\b(?:ROUPAS?|MADEIRA|PLASTICO|VARAL|PLAST|ROUP|MAD)\\b)",
            "CABELO|EMBALAGENS?|PACOTE DE|SACO|PAO|ALIMENTO|CHUPETA|CERVEJA|GRAVATA")
            .alsoKnownAs("pregador de roupa"));

    private CleaningItems() {}
}
