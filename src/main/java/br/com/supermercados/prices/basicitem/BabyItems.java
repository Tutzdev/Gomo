package br.com.supermercados.prices.basicitem;

import java.util.List;

final class BabyItems {

    private static final String AISLE = "Bebê";

    static final List<BasicItem> ALL = List.of(
        BasicItem.of(
            "fralda-p",
            "Fralda descartável P",
            AISLE,
            Measure.UN,
            "30",
            "^(?:FRALDA|FRALDAS|FRAL|FR)\\b(?=.*\\b(?:P|TAM P|P[0-9]+)\\b)(?!.*\\b(?:M|G|XG|XXG|GG|RN|EG|XXXG)\\b)",
            "GERIATRICA|GERIAT|GER|ADULTO|ADULT|PANO|TECIDO|PISCINA|BIGFRAL|BIGMAXI|TENA|PLENITUD|INCONTINENCIA"
                    + "|PIPI|PET|CAES|RECEM|PREMATURO|PANTS|CALCA|ROUPINHA|SWIM|JUV[A-Z]*|LUXO|ORTOPEDICA|BORDADA"
                    + "|DRYMAN|PARA P|LENCO|CREPE")
            .alsoKnownAs("fralda"),
        BasicItem.of(
            "fralda-m",
            "Fralda descartável M",
            AISLE,
            Measure.UN,
            "30",
            "^(?:FRALDA|FRALDAS|FRAL|FR)\\b(?=.*\\b(?:M|TAM M|M[0-9]+)\\b)(?!.*\\b(?:P|G|XG|XXG|GG|RN|EG|XXXG)\\b)",
            "GERIATRICA|GERIAT|GER|ADULTO|ADULT|PANO|TECIDO|PISCINA|BIGFRAL|BIGMAXI|TENA|PLENITUD|INCONTINENCIA"
                    + "|PIPI|PET|CAES|PANTS|CALCA|ROUPINHA|SWIM|JUV[A-Z]*|LUXO|ORTOPEDICA|BORDADA|DRYMAN|CREPE"
                    + "|LENCO")
            .alsoKnownAs("fralda"),
        BasicItem.of(
            "fralda-g",
            "Fralda descartável G",
            AISLE,
            Measure.UN,
            "30",
            "^(?:FRALDA|FRALDAS|FRAL|FR)\\b(?=.*\\b(?:G|TAM G|G[0-9]+)\\b)(?!.*\\b(?:P|M|XG|XXG|GG|RN|EG|XXXG)\\b)",
            "GERIATRICA|GERIAT|GER|ADULTO|ADULT|PANO|TECIDO|PISCINA|BIGFRAL|BIGMAXI|TENA|PLENITUD|INCONTINENCIA"
                    + "|PIPI|PET|CAES|PANTS|CALCA|ROUPINHA|SWIM|JUV[A-Z]*|LUXO|ORTOPEDICA|BORDADA|DRYMAN|CREPE"
                    + "|LENCO")
            .alsoKnownAs("fralda"),
        BasicItem.of(
            "fralda-xg",
            "Fralda descartável XG",
            AISLE,
            Measure.UN,
            "30",
            "^(?:FRALDA|FRALDAS|FRAL|FR)\\b(?=.*\\b(?:XG|EG|XG[0-9]+)\\b)(?!.*\\b(?:P|M|G|XXG|GG|RN|XXXG)\\b)",
            "GERIATRICA|GERIAT|GER|ADULTO|ADULT|PANO|TECIDO|PISCINA|BIGFRAL|BIGMAXI|TENA|PLENITUD|INCONTINENCIA"
                    + "|PIPI|PET|CAES|PANTS|CALCA|ROUPINHA|SWIM|JUV[A-Z]*|LUXO|DRYMAN|LENCO")
            .alsoKnownAs("fralda", "fralda extra grande"),
        BasicItem.of(
            "fralda-xxg",
            "Fralda descartável XXG",
            AISLE,
            Measure.UN,
            "30",
            "^(?:FRALDA|FRALDAS|FRAL|FR)\\b(?=.*\\b(?:XXG|XXG[0-9]+)\\b)",
            "GERIATRICA|GERIAT|GER|ADULTO|ADULT|PISCINA|BIGFRAL|TENA|PLENITUD|PET|CAES|PANTS|CALCA|ROUPINHA|SWIM"
                    + "|JUV[A-Z]*|XXXG|LENCO")
            .alsoKnownAs("fralda"),
        BasicItem.of(
            "lenco-umedecido",
            "Lenço umedecido",
            AISLE,
            Measure.UN,
            "48",
            "^(?:TOALHAS?|LENCOS?|LENC|TOALHINHAS?|TOAL)\\b(?=.*\\b(?:UMEDECID[AO]S?|UMED|UMEDEC|UMID[AO]S?|UMEDE"
                    + "|UM)\\b)",
            "DEMAQUILANTE|MAQUIAGEM|INTIM[AO]S?|MULTIUSO|DESINFETANTE|VEJA|PET|PETS|CAES|LIMPEZA|ADULTO"
                    + "|ANTISSEPTIC[AO]|ALCOOL|FACIAL|LYSOFORM|OCULOS|LYSOL|HIGIENICO|PAPEL|MICELAR|ANTIBAC[A-Z]*"
                    + "|TELA|GERIATRIC[AO]|MOVEIS|KIT|ECOBRIL|BETTANIN|MAOS|DISPENSER|AUTOMOTIVO|POWERPETS|FEMEAS")
            .alsoKnownAs("toalha umedecida", "lenço de bebê"),
        BasicItem.of(
            "mucilon",
            "Cereal infantil",
            AISLE,
            Measure.KG,
            "0.4",
            "^(?:CEREAL|MUCILON|CER|CEREAL INFANTIL|MINGAU|FARINHA)\\b(?=.*\\b(?:MUCILON|INFANTIL|MILNUTRI"
                    + "|CREMOGEMA|NUTRILON|INF)\\b)",
            "SNACK|ORGANICO|[0-9]+ML|LACTEA|PRONTO|BEBIDA|NUTRIDAY|SUCRILHOS|CHOCOLATE|PACOTINHO|FLOCOS DE"
                    + "|BISCOITO|CRUNCH|BARRA|SNOW|ZERO|FRUTAPAPA")
            .alsoKnownAs("mucilon", "mingau", "farinha de bebê"),
        BasicItem.of(
            "farinha-lactea",
            "Farinha láctea",
            AISLE,
            Measure.KG,
            "0.21",
            "^(?:FARINHA|FAR) LACTEA\\b",
            "BARRA|BISCOITO|CHOCOLATE|BANANA|ZERO|LIQUIDA|PRONTA")
            .alsoKnownAs("farinha láctea nestlé"));

    private BabyItems() {}
}
