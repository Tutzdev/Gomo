package br.com.supermercados.prices.basicitem;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;

class BasicItemsTest {

    private static final Set<String> COVERED_INLINE = Set.of(
            "acem", "acucar-cristal", "acucar-refinado", "alcatra", "arroz-branco", "banana-nanica",
            "banana-prata", "batata", "cafe-em-po", "carne-moida", "cebola", "coxa-e-sobrecoxa", "coxao-mole",
            "detergente", "farinha-de-trigo", "feijao-carioca", "feijao-preto", "iogurte-natural",
            "leite-integral", "macarrao-espaguete", "manteiga", "margarina", "mucarela", "musculo",
            "oleo-de-soja", "ovos-brancos", "pao-de-forma", "pao-de-hamburguer", "pao-frances",
            "papel-higienico", "patinho", "peito-de-frango", "presunto", "refrigerante", "sabao-em-po",
            "sal-refinado", "tomate");

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource(delimiter = '|', value = {
        "Pão de Hambúrguer Plusvita Com gergelim 420g | pao-de-hamburguer",
        "Pão para Hambúrguer Bauducco 200g | pao-de-hamburguer",
        "Pao De Hamburguer Panco Com 6 Unidades 300gr | pao-de-hamburguer",
        "Pão de Hambúrguer com 4 unidades | pao-de-hamburguer",
        "Plusvita Pao Hamburguer 420g C Gerg | pao-de-hamburguer",
        "Pao Hamburger Delamarie 200G | pao-de-hamburguer",
        "PAO DE HAMBURGUER C/15 UND | pao-de-hamburguer",
        "PAO HAMBUGUER PLUS VITA 420G | pao-de-hamburguer",
        "Pão P/Hambúrguer Wickbold Gergelim | pao-de-hamburguer",
        "Pao Hamburguer Plus Vita Artesano 420g | pao-de-hamburguer",
        "Pão De Forma Kim Nobre Original 500G | pao-de-forma",
        "Pao De Forma Wickbold Tradicional 450g | pao-de-forma",
        "Carne Bovina Acem Reserva Resfriada Venda 1kg | acem",
        "Carne Bov. Acem Reserva Kg Ban (preço de 1 kg) | acem",
        "Carne Bovina Acem Porc Minerva Atc Kg (preço de 1 kg) | acem",
        "Carne 2a  Acem S Osso Bandeja Kg (preço de 1 kg) | acem",
        "Carne Bovina Patinho Jbs Porcionado 1kg | patinho",
        "PATINHO (preço de 1 kg) | patinho",
        "Patinho Extra Limpo | patinho",
        "Bife Patinho Res. Kg Bdj (preço de 1 kg) | patinho",
        "Carne Patinho Moido (preço de 1 kg) | carne-moida",
        "Acém Moído Better Beef 500G | carne-moida",
        "Carne Moida Bovina Friboi 500g | carne-moida",
        "Paleta Moída (preço de 1 kg) | carne-moida",
        "Carne 1a  Coxao Mole Bandeja Kg (preço de 1 kg) | coxao-mole",
        "Músculo Dianteiro (preço de 1 kg) | musculo",
        "CORACAO ALCATRA MATURATTA JBS KG (preço de 1 kg) | alcatra",
        "Filé de Peito de Frango Bio Sadia 1kg | peito-de-frango",
        "Coxa Sobecoxa Frango Lar Bandeja 1kg | coxa-e-sobrecoxa",
        "Arroz Tipo 1 Prime Raroz 5 Kg | arroz-branco",
        "Arroz Branco Tipo 1 Prato Fino 2Kg | arroz-branco",
        "Feijao Carioca Da Casa Tipo 1 1Kg | feijao-carioca",
        "Feijao Preto Bomchef Tipo 1 1kg | feijao-preto",
        "Acucar Ref. Uniao 1kg | acucar-refinado",
        "Óleo De Soja Liza 900 Ml | oleo-de-soja",
        "Cafe Santa Monica Prata 500gr | cafe-em-po",
        "Café torrado e moido tradicional Caboclo vacuo 250g | cafe-em-po",
        "LEITE INTEGRAL SHEFA 1L | leite-integral",
        "Leite Longa Vida Integral Paulista 1L | leite-integral",
        "Farinha de Trigo Rosa Branca Tipo 1 1kg | farinha-de-trigo",
        "MACARRAO GALO ESPAGUETE FIDELINHO N10 500G | macarrao-espaguete",
        "SAL REFINADO CISNEI 1KG | sal-refinado",
        "Ovos Grande Brancos Granja Gemar com 12 Unidades | ovos-brancos",
        "Ovos Branco Gde Iana Filme 30un | ovos-brancos",
        "Manteiga Itambe 200g C/sal Tab | manteiga",
        "Margarina Qualy 250g C/sal | margarina",
        "BATATA LAVADA KG (preço de 1 kg) | batata",
        "Batata Escovada 1kg | batata",
        "Cebola Graúda kg (preço de 1 kg) | cebola",
        "Tomate Italiano 500g | tomate",
        "Pão Francês (preço de 1 kg) | pao-frances",
        "Queijo Mussarela Fatiado Président 150G | mucarela",
        "Queijo Muçarela Estrela Do Norte 300g | mucarela",
        "Queijo Muzzarela Kg Peca (preço de 1 kg) | mucarela",
        "Presunto Cozido Sadia Sem Capa 200g | presunto",
        "PRESUNTO SEARA KG (preço de 1 kg) | presunto",
        "Iogurte Natural Batavo Integral 160g | iogurte-natural",
        "Iogurte Integral Natural Nestlé Copo 170g | iogurte-natural",
        "REFRIGERANTE MANTIQUEIRA GUARANA TRADICIONAL 2L | refrigerante",
        "Refr. Coca-cola 3l Original | refrigerante",
        "Pepsi Cola 2l | refrigerante",
        "Detergente Líquido Ypê Neutro 500ml | detergente",
        "DET LIMPOL NEUTRO 50 500ml | detergente",
        "Sabão em Pó Tixan Ypê Primavera 1,6Kg | sabao-em-po",
        "SABAO PO OMO 700G | sabao-em-po",
        "Lava Roupa Omo 1,6kg Lav. Perf | sabao-em-po",
        "Lava-Roupas Em Pó Lavanda Omo 800G | sabao-em-po",
        "Deterg. Ype 500ml Neutro | detergente",
        "Pão De Sal Royal (preço de 1 kg) | pao-frances",
        "FEIJAO GRANFINO CARI 1kg | feijao-carioca",
        "FEIJAO CALDAO CARIOC 1.0 kg | feijao-carioca",
        "SAL CISNE 1KG | sal-refinado",
        "Qjo Mussarela Relyal Kg (preço de 1 kg) | mucarela",
        "Papel Higiênico Cotton Folha Dupla 12 Rolos | papel-higienico",
        "PAPEL HIG FAMILIAR FD 30M L12P11 | papel-higienico"
    })
    void everydayNamesFromTheMarketsMatchTheirBasicItem(String name, String slug) {
        assertThat(BasicItems.match(name)).map(BasicItem::slug).contains(slug);
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', value = {
        "Pao de Hamburguer Gluten Free Schar 130g",
        "Hambúrguer de Frango Seara 672g Congelado",
        "Carne Bovina Acem E Pescoco Friboi Reserva Congelada 1kg",
        "Carne Suina Alcatra Sulita Sem Osso Temperado Congelado 1kg",
        "Peito de Frango Defumado Perdigão Ouro (preço de 1 kg)",
        "Nuggets Sadia Peito De Frango Legumes 275G",
        "Escondidinho De Carne Moída E Purê De Batata Sadia 600G",
        "Carne Moída Vegetal Superbom 390G",
        "Arroz Japonês Mirokumai 5kg",
        "Arroz Carreteiro Cozinha & Sabor Tio João 175G",
        "Feijao Carioca Camil Pronto 38",
        "Farinha De Trigo Mirella Para Pastel 5Kg",
        "Massa Espaguete Renata Sem Glúten 500g",
        "Palmito Pupunha Spaghetti Golden Palm 255G",
        "Ovo Páscoa Lacta Hotwheels 166g",
        "Molho De Tomate Knorr Desidratado 38G",
        "Batata Pré-frita Carinhas Congelada Bem Brasil Pacote 1,05kg",
        "Batata Jacker Crisps 100g Churrasco",
        "Tomate Pramesa Pelati 400gr",
        "Tomate Uva Tomatinho 180g",
        "Cebola Caramelizada Queensberry 310G",
        "Cebola Granulada Kitano 50G",
        "Manteiga Capilar Novex 500g",
        "MANTEIGA VEGETAL NATUTERRA DE AVEIA 200G",
        "Ovos Verm Mantiqueira Happy Eg",
        "Mistura para Pão Francês BTX 25kg",
        "FEIJAO CARIOQUINHA GRANFINO 1KG",
        "Vassoura Carioquinha Nagib",
        "File Peito Moido Cong. Copacol",
        "Carne Sui. Alcatra Sulita Kg T (preço de 1 kg)",
        "Coxa E Sobrecoxa De Pato 480G",
        "Filé De Sobrecoxa Com Chimichurri Aurora 800G",
        "PEITO FGO SADIA EM CUBOS TEMP COZ CONG 400gr",
        "Arroz Carnaroli Paganini 1Kg",
        "Arroz Preto Tio João 500g",
        "Feijão Carioca Temperado Bordon 300G",
        "Cafe Po 3 Coracoes 250g Descaf",
        "Cafe Drip 3c Tradicional Pc 10g",
        "Espaguete Nissin 500g 3 Min",
        "Pao Forma Nutrella 450g 14 Gra",
        "Margarina Qualy Liquida Tradicional 500g",
        "Óleo Misto de Soja e Oliva St. Isabel 500ml",
        "Sal Refinado Saleiro Ovo Cisne 100G",
        "Queijo Mussarela Búfala Bom Destino Lanche 300g",
        "Queijo Mussarela Crioulo Zero Lactose Fatiado Embalagem 150G",
        "Presunto Parma Sadia 100g",
        "Presunto Cru Fatiado Villani 100g",
        "Iogurte Natural Batavo 160g Tangerina",
        "REFRIGERANTE COCA COLA ZERO 350ML",
        "Refr. Coca-cola 600ml S/ Acuca",
        "Refr. H2o 1,5l Limao",
        "Detergente Em Pó Finish Power Powder 1Kg",
        "Detergente Em Pastilhas Para Lava Louças Limpol 315G 20 Pastilhas",
        "SABAO PO COCO RUTH 500G",
        "LAVA ROUPA RUTH 500ML COCO",
        "Deterg. Conc. Ype 406g Neutro",
        "Papel Higiênico Albamax 300 Metros C/8 Branco"
    })
    void lookAlikesStayOutOfTheBasicItems(String name) {
        assertThat(BasicItems.match(name)).isEmpty();
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvFileSource(resources = "/fixtures/basic-items/accepted.csv", delimiter = '|')
    void realNamesMatchTheirBasicItem(String name, String slug) {
        assertThat(BasicItems.match(name)).map(BasicItem::slug).contains(slug);
    }

    @ParameterizedTest(name = "{0} is not {1}")
    @CsvFileSource(resources = "/fixtures/basic-items/look-alikes.csv", delimiter = '|')
    void lookAlikesAreNotTheBasicItem(String name, String slug) {
        assertThat(BasicItems.find(slug)).isPresent();
        assertThat(BasicItems.match(name)).map(BasicItem::slug).isNotEqualTo(Optional.of(slug));
    }

    @ParameterizedTest
    @ValueSource(strings = {"accepted.csv", "look-alikes.csv"})
    void everyNewItemIsCoveredOnBothSides(String file) throws IOException {
        Set<String> covered = Files.readAllLines(Path.of("src/test/resources/fixtures/basic-items", file)).stream()
                .map(line -> line.substring(line.lastIndexOf('|') + 1).strip())
                .collect(Collectors.toSet());

        assertThat(BasicItems.all())
                .filteredOn(item -> !COVERED_INLINE.contains(item.slug()))
                .allSatisfy(item -> assertThat(covered).contains(item.slug()));
    }

    @Test
    void slugsAreUniqueAndFitTheDatabaseColumn() {
        assertThat(BasicItems.all()).extracting(BasicItem::slug).doesNotHaveDuplicates();
        assertThat(BasicItems.all()).allSatisfy(item -> assertThat(item.slug()).hasSizeLessThanOrEqualTo(64));
    }

    @ParameterizedTest(name = "{1} {0} -> {2}")
    @CsvSource(delimiter = '|', value = {
        "Pão de Hambúrguer Plusvita Com gergelim 420g | KG | 0.42",
        "Pao De Hamburguer Panco Com 6 Unidades 300gr | KG | 0.3",
        "Pão Para Hambúrguer Kim 200G Com 4Un | KG | 0.2",
        "Pão de Hambúrguer (preço de 1 kg) | KG | 1",
        "Carne Em Embalagem A Vacuo Patinho Peca Kg ( Peso Aproximado 500G ) (preço de 1 kg) | KG | 1",
        "Batata Pré-frita Bem Brasil 1,05kg | KG | 1.05",
        "Óleo De Soja Liza 900 Ml | L | 0.9",
        "Óleo de Soja Vila Velha 18L | L | 18",
        "Ovos Branco Gde Iana Filme 30un | UN | 30",
        "OVOS BRANCOS EXTRA C/12 | UN | 12",
        "Ovo Branco Dúzia | UN | 12",
        "Leite Integral Caixa 12 x 1L | L | 12",
        "PAPEL HIG FAMILIAR FD 30M L12P11 | UN | 12",
        "PAPEL HIGIENICO CARINHO PREMIUM SOFT L12P11 12.0 un | UN | 12",
        "Papel Higiênico Deluxe Folha Dupla 20m LV 12 PG 11 Rolos | UN | 12",
        "Papel Higienico Neve Neutro Folha Dupla Pague 15 Leve 16 De 30m | UN | 16",
        "Papel Higienico Mimmo Neutro Folha Dupla 6x40m | UN | 6",
        "Papel Higiênico Cotton Folha Dupla 24 Rolos | UN | 24",
        "PAPEL HIGIENICO NEVE F DUPLA 20M C/12 | UN | 12",
        "Sabão em Pó Tixan Ypê Primavera 1,6Kg | KG | 1.6",
        "Sabão Em Pó Lavagem Perfeita Grátis 200G Omo 800G | KG | 0.8",
        "Lava Roupas Brilhante Limpeza Total Gratis150g 1,6kg | KG | 1.6",
        "Lava Roupa Omo Lv1,6 Pg1,280kg | KG | 1.6",
        "Cafe Pilao Almofada Leve 500 Pague 450G | KG | 0.5",
        "Detergente Líquido Omo Multiação Leve 3 Pague 2,5L | L | 3",
        "Lava Roupas Tixan Ype Maciez Leve + Pague - 1,6 Kg | KG | 1.6",
        "Molho Shoyu Supra 1,010ml | L | 1.01",
        "Iogurte Liquido Vigor Morango 1,260g | KG | 1.26",
        "Papel Aluminio Mello 30cmx7.5m | M | 7.5",
        "Rolo Aluminio Mil 30x7,5 | M | 7.5",
        "Filme Pvc Mello 28x30m Un | M | 30",
        "Fio Dental Colgate 50m Menta | M | 50"
    })
    void packageSizesAreReadInTheUnitOfTheItem(String name, Measure measure, BigDecimal expected) {
        Optional<BigDecimal> size = PackageSize.of(measure, name, null, null, null);

        assertThat(size).hasValueSatisfying(amount -> assertThat(amount).isEqualByComparingTo(expected));
    }

    @Test
    void declaredQuantityIsUsedWhenTheNameHasNoSize() {
        Optional<BigDecimal> size = PackageSize.of(
            Measure.KG,
            "Pão P/Hambúrguer Wickbold Gergelim",
            null,
            new BigDecimal("320"),
            "G");

        assertThat(size).hasValueSatisfying(amount -> assertThat(amount).isEqualByComparingTo("0.32"));
    }

    @Test
    void unknownSizeStaysUnknown() {
        assertThat(PackageSize.of(Measure.KG, "Patinho Extra Limpo", null, null, null)).isEmpty();
        assertThat(PackageSize.of(Measure.L, "Agua Min Acquissima S Gas Pet 1,5ml", null, null, null)).isEmpty();
    }

    @Test
    void aCountCutByTheThirtyLetterLimitIsIgnored() {
        assertThat(PackageSize.of(Measure.UN, "Saco Lixo Casa De Mae 100l C/1", null, BigDecimal.ONE, "UN")).isEmpty();
    }

    @Test
    void promotionalPacksMultiplyOnlyTheSizeOfOnePackage() {
        BasicItem bakingPowder = BasicItems.find("fermento-quimico").orElseThrow();
        BasicItem powderedJuice = BasicItems.find("refresco-em-po").orElseThrow();

        assertThat(bakingPowder.packageAmount("Fermento Em Pó Royal 100g Leve 12 Pague 11", null, null, null))
                .hasValueSatisfying(amount -> assertThat(amount).isEqualByComparingTo("1.2"));
        assertThat(powderedJuice.packageAmount("Refresco Em Pó Tang Laranja 180G Leve 10 E Pague 8", null, null, null))
                .hasValueSatisfying(amount -> assertThat(amount).isEqualByComparingTo("0.18"));
    }

    @Test
    void anItemSoldByThePieceWithoutSizeIsOnePiece() {
        BasicItem lettuce = BasicItems.find("alface-crespa").orElseThrow();

        assertThat(lettuce.packageAmount("Alface Crespa Hidropônica", null, null, null)).contains(BigDecimal.ONE);
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
        "leite-integral, L",
        "caldo-de-galinha, 100 g",
        "desodorante-roll-on, 100 ml",
        "guardanapo, 100 un",
        "papel-aluminio, m"
    })
    void smallPackagesAndLargeCountsArePricedPerHundred(String slug, String measure) {
        assertThat(BasicItems.find(slug)).map(BasicItem::pricedMeasure).contains(measure);
    }

    @Test
    void typicalPackagesSkipBulkAndTinyOnes() {
        BasicItem bread = BasicItems.find("pao-de-hamburguer").orElseThrow();

        assertThat(bread.typicalPackage(new BigDecimal("0.42"))).isTrue();
        assertThat(bread.typicalPackage(new BigDecimal("0.2"))).isTrue();
        assertThat(bread.typicalPackage(new BigDecimal("0.6"))).isTrue();
        assertThat(bread.typicalPackage(BigDecimal.ONE)).isFalse();
        assertThat(bread.typicalPackage(new BigDecimal("0.13"))).isFalse();
        assertThat(bread.typicalPackage(new BigDecimal("5"))).isFalse();
        assertThat(bread.typicalPackage(null)).isFalse();
    }

    @Test
    void searchFindsItemsByEverydayWords() {
        assertThat(BasicItems.search("pão de hambúrguer")).extracting(BasicItem::slug).containsExactly("pao-de-hamburguer");
        assertThat(BasicItems.search("feijões")).extracting(BasicItem::slug)
                .startsWith("feijao-carioca", "feijao-preto");
        assertThat(BasicItems.search("acem")).extracting(BasicItem::slug).containsExactly("acem");
        assertThat(BasicItems.search("de")).isEmpty();
        assertThat(BasicItems.search("maçã")).extracting(BasicItem::slug).doesNotContain("macarrao-espaguete");
        assertThat(BasicItems.search("limpeza")).extracting(BasicItem::aisle).containsOnly("Limpeza");
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
        "leite, leite-integral",
        "mussarela, mucarela",
        "limões, limao-taiti",
        "qboa, agua-sanitaria",
        "bombril, la-de-aco",
        "miojo, macarrao-instantaneo",
        "xampu, shampoo",
        "dezinfetante, desinfetante",
        "papel igienico, papel-higienico",
        "arroz 5kg, arroz-branco",
        "arroz tio joao 5kg, arroz-branco",
        "saco de lixo 50 litros, saco-de-lixo-50",
        "fralda g, fralda-g"
    })
    void popularNamesTyposAndSizesFindTheItemFirst(String query, String slug) {
        assertThat(BasicItems.search(query)).first().extracting(BasicItem::slug).isEqualTo(slug);
    }
}
