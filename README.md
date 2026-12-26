# Spolehlivost cílových cen a investičních doporučení

> **Autor:** Petr Chrz
> 
> **Datum:** duben 2025
> 
> **Kontext:** Bakalářská práce, ZČU v Plzni (Fakulta ekonomická, Informační management)
> 
> **Plný text práce:** [DSpace ZČU (PDF)](https://hdl.handle.net/11025/66098)
> 
> **Technologie:** MS Excel, Power Query (M), Java (Apache POI)
> 
> **Navazující projekty:** [Úspěšnost investičních doporučení na BCPP (Power BI)](https://github.com/petachrz/powerbi-uspesnost-investicnich-doporuceni), [Typologie chování finančních analytiků na BCPP (Python, Jupyter Notebook)](https://github.com/petachrz/typologie-financnich-analytiku-bcpp)

## Úvod

Tento repozitář je shrnutím bakalářské práce *Spolehlivost cílových cen a investičních doporučení* (Chrz, 2025), ve které byla hodnocena úspěšnost investičních doporučení a cílových cen finančních analytiků na Burze cenných papírů Praha (BCPP). Konkrétně se investičním doporučením a cílovou cenou rozumí:

- **Investiční doporučení:** stanovisko finančního analytika k budoucímu vývoji akcie (doporučení ke koupi či prodeji dané akcie).
- **Cílová cena:** odhad budoucí tržní ceny akcie v horizontu jednoho roku.

Celkem bylo analyzováno **4 122 doporučení** vydaných v období od **1. 1. 2012 do 31. 1. 2024** pro pět akciových titulů na BCPP: ČEZ, Erste Group (ERSTE), Komerční banka (KB), Philip Morris (TABAK) a Vienna Insurance Group (VIG). Každé doporučení bylo porovnáno s denním vývojem příslušného akciového kurzu v následujících 12 měsících, přičemž výsledky byly vyhodnoceny jak z hlediska celkové úspěšnosti a přesnosti odhadů, tak z pohledu drobných investorů.

Princip investičních doporučení a cílových cen je znázorněn na schématu níže (Obr. 1).

**Obr. 1: Ilustrační schéma cílových cen**

![Obrázek 1: Princip fungování cílových cen (na příkladu ČEZ)](img/cilove_ceny_gemini.jpeg "Obrázek 1: Princip fungování cílových cen (na příkladu ČEZ)")

*Vygenerováno na základě vlastních podkladů modelem Gemini 3 Flash Image (2026).*

## Hlavní zjištění

Analýza cílových cen ukázala, že i přes výrazný optimismus analytiků se jejich odhady na roční bázi skutečnému vývoji trhu často vzdalují. Vykazují omezenou úspěšnost i slabou přesnost a drobným investorům přinášejí citelně nižší zhodnocení, než naznačují. Konkrétně z [výsledků práce](#výsledky-analýzy) plynou následující závěry:

- **Analytici jsou silně optimističtí, ale jen s omezenou úspěšností:** Růst akciového kurzu analytici očekávali v 78,02 % případů (u KB dokonce v 87,20 %), celková úspěšnost přesto činila pouze 60,99 %, tj. 2 514 cílových cen, a ve 42,29 % případů se cena po jednom roce vyvíjela jiným směrem, než předpovídali. Po vyřazení dominantní ERSTE, která tvoří \~57 % vzorku, úspěšnost klesá na 56,74 %.

- **Cílové ceny spíše reflektují aktuální tržní situaci než budoucí cenu akcie:** Více než třetina dosažených cílových cen (35,60 %) se naplnila již během prvního měsíce a 80,07 % do půl roku od vydání. V kombinaci se slabým odhadem ročního směru tak vykazují nízkou dlouhodobou predikční schopnost.

- **Přesnost odhadů je nízká a rozptyl značný:** V pásmu ±5 % od ročních extrémů skončila jen čtvrtina odhadů a v širším pásmu ±10 % jen 46 %, tedy více než polovina cílových cen (54 %) se odchýlila o více než 10 %. Směrodatná odchylka 19,25 % navíc poukazuje na výraznou nekonzistenci predikcí.

- **Skutečný výnos drobného investora je téměř 4× nižší než očekávaný:** V průměru analytici očekávali výnos 17,87 %, na základě zvolených obchodních pravidel však skutečný výnos dosáhl pouhých 4,84 %, tedy o 13,03 p. b. méně. Hranici 3,5 % překonala pouze ERSTE (7,78 %), zatímco ČEZ skončil v průměrné ztrátě (-0,90 %) a KB těsně nad nulou (0,82 %).

- **Nenaplněné cílové ceny nesou výrazné riziko ztráty:** Zatímco zhruba polovina doporučení (50,51 %) skončila v pásmu 0 % až +15 %, čtvrtina (25,62 %) nepřinesla žádný zisk a hlubší ztráty celkový výsledek podstatně srazily. U 1 608 nenaplněných cílových cen navíc skutečný výnos zaostal za očekávaným v průměru o 33,41 p. b.

Na základě zjištěných výsledků nelze proto investiční doporučení považovat za spolehlivý nástroj pro investiční rozhodování a tvorbu obchodní strategie.

## Metodika práce

Následující část shrnuje metodický postup práce, původ vstupních dat a jejich přípravu v Power Query, vyhodnocení úspěšnosti cílových cen pomocí vlastního programu v Javě i závěrečné shrnutí výsledků v MS Excel. Celý proces je znázorněn na schématu níže (Obr. 2).

**Obr. 2: Postup zpracování a analýzy dat**

```mermaid
flowchart LR
    A["Patria.cz<br/>(doporučení a akciové kurzy)"] -->|stažení| B["MS Excel + Power Query (M)<br/>(čištění a transformace dat)"]
    B -->|načtení| C["Java (Apache POI)<br/>(úspěšnost, přesnost, doba dosažení<br/>a další finanční metriky)"]
    C -->|export CSV| D["MS Excel<br/>(souhrnné tabulky a grafy)"]
```

### Původ a transformace dat

Pro účely této práce byla data získána z portálu Patria.cz a následně importována do MS Excel, kde byla zpracována s využitím vytvořených funkcí v editoru Power Query (surová data nejsou s ohledem na licenční podmínky zdroje součástí repozitáře). Pro každý z pěti akciových titulů lze získaná data rozdělit do dvou kategorií:

#### Investiční doporučení

Pro hodnocení úspěšnosti bylo v této práci využito **datum vydání a cílová cena**. Zdrojová sada dále obsahovala investiční společnost, předchozí i aktuální doporučení a změnu oproti předchozímu hodnocení, přičemž tyto údaje byly v datasetu ponechány pro případnou další analýzu.

Kromě formální přípravy dat (nastavení záhlaví a datových typů) transformace zahrnovala následující kroky:

1. **Odstranění chybných hodnot** – vyřazena doporučení s nekompletními údaji ve sloupcích datum vydání a cílová cena.
2. **Odstranění neplatných doporučení** – vyřazeny záznamy s aktuálním doporučením *„V revizi“*.
3. **Omezení časového období** – ponechány záznamy v rozmezí **1. 1. 2012 – 31. 1. 2024**.
4. **Odstranění duplicitních záznamů** – duplicitní záznamy byly identifikovány na základě data vydání, aktuálního doporučení a cílové ceny.
5. **Odstranění odlehlých hodnot** *(navazující krok mimo funkci Power Query)* – identifikace a vyřazení zjevných chyb proběhly pomocí bodového grafu (hodnoty lišící se v řádu stovek až tisíců procent).

<details>
<summary><strong>Zdrojový kód funkce v jazyce M pro transformaci investičních doporučení</strong></summary>

```powerquery
/*
 * cleanTargetPrices
 * Cleans and standardizes raw investment recommendation and target price tables
 * for Prague Stock Exchange (BCPP) stocks:
 *  - Promotes headers and enforces data types
 *  - Removes error rows and "In review" ("V revizi") entries
 *  - Restricts records to the analyzed period (2012-01-01 to 2024-01-31)
 *  - Deduplicates recommendations based on Date, Current Recommendation, and Target Price
 */
let
    cleanTargetPrices = (inputTable as table) as table =>
        let
            // Promote the first row to column headers
            #"Promoted Headers" = Table.PromoteHeaders(inputTable, [PromoteAllScalars = true]),
            // Set appropriate data types for each column
            #"Changed Type" = Table.TransformColumnTypes(
                #"Promoted Headers",
                {
                    {"Cílová cena", Int64.Type},
                    {"Aktuální doporučení", type text},
                    {"Předchozí doporučení", type text},
                    {"Investiční společnost", type text},
                    {"Datum", type date}
                }
            ),
            // Remove rows with type conversion errors in key columns
            #"Removed Errors" = Table.RemoveRowsWithErrors(#"Changed Type", {"Datum", "Cílová cena"}),
            // Filter out recommendations currently under review ("V revizi")
            #"Filtered Rows" = Table.SelectRows(#"Removed Errors", each [Aktuální doporučení] <> "V revizi"),
            // Restrict records to the analyzed period (2012-01-01 to 2024-01-31)
            #"Filtered Dates" = Table.SelectRows(
                #"Filtered Rows", each [Datum] >= #date(2012, 1, 1) and [Datum] <= #date(2024, 1, 31)
            ),
            // Remove duplicate rows based on key columns
            #"Removed Duplicates" = Table.Distinct(
                #"Filtered Dates", {"Datum", "Aktuální doporučení", "Cílová cena"}
            )
        in
            #"Removed Duplicates"
in
    cleanTargetPrices
```

</details>

#### Historická tržní data

Datová sada obsahovala **denní časové řady cen akcií** (otevírací a zavírací cenu, denní minimum a maximum zaokrouhlené na celá čísla), denní procentuální změny cen, objem obchodů a počet zobchodovaných akcií. Pro samotnou analýzu zde byly využity pouze **denní ceny akcií (otevírací, zavírací, minimum, maximum) a příslušná data obchodních dnů**.

Po základní úpravě tabulky (vyčištění hlavičky a nastavení datových typů) transformace zahrnovala následující kroky:

1. **Odstranění řádků s chybnými hodnotami** – vyřazeny záznamy s neplatnými hodnotami v cenových údajích, denní změně či datu obchodního dne.
2. **Odstranění řádků s prázdnou otevírací cenou** – vyřazeny záznamy bez uvedené otevírací ceny.
3. **Omezení časového období** – ponechány záznamy s datem od **1. 1. 2012** a mladším.
4. **Odstranění záznamů s nulovými hodnotami** – vyřazeny řádky, kde některý z cenových údajů obsahoval hodnotu 0.
5. **Nahrazení chybějících hodnot denní změny** – chybějící hodnoty procentuální denní změny ceny doplněny hodnotou 0 (pro zachování úplnosti číselného sloupce a případnou další analýzu).

<details>
<summary><strong>Zdrojový kód funkce v jazyce M pro transformaci tržních dat akcií</strong></summary>

```powerquery
/*
 * cleanMarketData
 * Cleans and standardizes raw daily stock market data tables for Prague Stock
 * Exchange (BCPP) stocks:
 *  - Removes optional Column10 and strips metadata/double-header rows
 *  - Promotes headers and enforces data types
 *  - Removes error rows, null Open values, and records with zero OHLC prices
 *  - Restricts records to dates from 2012-01-01 onwards
 *  - Replaces null values in the Change column with 0
 */
let
    cleanMarketData = (inputTable as table) as table =>
        let
            // Remove Column10 if it exists
            #"Deleted Columns" = try Table.RemoveColumns(inputTable, {"Column10"}) otherwise inputTable,
            // Skip the first 7 rows
            #"Removed Top Rows" = Table.Skip(#"Deleted Columns", 7),
            // Promote the first row to column headers
            #"Promoted Headers" = Table.PromoteHeaders(#"Removed Top Rows", [PromoteAllScalars = true]),
            // Remove the next first row (in case of a double header)
            #"Removed Top Rows1" = Table.Skip(#"Promoted Headers", 1),
            // Set appropriate data types for each column
            #"Changed Type" = Table.TransformColumnTypes(
                #"Removed Top Rows1",
                {
                    {"Datum / #(lf)Date", type date},
                    {"Měna / #(lf)Currency", type text},
                    {"Zahájení / #(lf)Open", Int64.Type},
                    {"Závěr / #(lf)Close", Int64.Type},
                    {"Změna ceny / #(lf)Change", type number},
                    {"Denní minimum / #(lf)Day low", Int64.Type},
                    {"Denní maximum / #(lf)Day high", Int64.Type},
                    {"Objem celkem / #(lf)Volume", Int64.Type},
                    {"Objem obchodů / #(lf)Turnover", Int64.Type}
                }
            ),
            // Remove rows with type conversion errors in key columns
            #"Removed Errors" = Table.RemoveRowsWithErrors(
                #"Changed Type",
                {
                    "Datum / #(lf)Date",
                    "Zahájení / #(lf)Open",
                    "Závěr / #(lf)Close",
                    "Změna ceny / #(lf)Change",
                    "Denní minimum / #(lf)Day low",
                    "Denní maximum / #(lf)Day high"
                }
            ),
            // Remove rows with null values in "Open"
            #"Filtered Open Rows" = Table.SelectRows(#"Removed Errors", each ([#"Zahájení / #(lf)Open"] <> null)),
            // Filter data starting from 2012
            #"Filtered Dates" = Table.SelectRows(
                #"Filtered Open Rows", each [#"Datum / #(lf)Date"] >= #date(2012, 1, 1)
            ),
            // Remove rows where Open, Close, Day low, or Day high equals 0
            #"Removed Null Rows" = Table.SelectRows(
                #"Filtered Dates",
                each
                    [#"Zahájení / #(lf)Open"] <> 0
                    and [#"Závěr / #(lf)Close"] <> 0
                    and [#"Denní minimum / #(lf)Day low"] <> 0
                    and [#"Denní maximum / #(lf)Day high"] <> 0
            ),
            // Replace null values in the "Change" column with 0
            #"Replaced Null Values" = Table.ReplaceValue(
                #"Removed Null Rows", null, 0, Replacer.ReplaceValue, {"Změna ceny / #(lf)Change"}
            )
        in
            #"Replaced Null Values"
in
    cleanMarketData
```

</details>

### Hodnocení úspěšnosti cílových cen

Transformované datové listy byly následně pomocí knihovny Apache POI načteny do [vlastního programu v jazyce Java](src/main/java/cz/petrchrz). S ohledem na rozsah vstupních dat a efektivitu výpočtů byla doporučení uložena ve třech paralelních polích pro datum vydání, cílovou cenu a vydavatele, zatímco historické kurzy byly drženy ve dvourozměrném poli s `HashMap` indexem umožňujícím okamžité vyhledání konkrétního obchodního dne. Pro každou sledovanou akcii program vygeneroval samostatný CSV soubor obsahující analýzu jednotlivých cílových cen, který posloužil pro souhrnné zpracování v MS Excel. Přehled struktury repozitáře a jednotlivých tříd je uveden v rozbalovací sekci níže.

<details>
<summary><strong>Struktura repozitáře</strong></summary>

```text
├── img/
│   ├── cilove_ceny_gemini.jpeg          # Ilustrační náhled / schéma (Obr. 1)
│   ├── frekvence_dosazeni.png           # Časové rozložení dosažených cílových cen (Obr. 3)
│   ├── presnost.png                     # Distribuce přesnosti cílových cen (Obr. 4)
│   └── skutecne_vynosy.png              # Distribuce skutečných výnosů (Obr. 5)
├── power_query/
│   ├── cleanMarketData.pq               # Funkce v jazyce M pro transformaci tržních dat
│   └── cleanTargetPrices.pq             # Funkce v jazyce M pro transformaci doporučení
├── src/main/java/cz/petrchrz/
│   ├── AnalysisResult.java              # Model výsledku a výpočet finančních metrik pro CSV
│   ├── CsvWriter.java                   # Export výsledků a hlavičky do CSV souborů
│   ├── ExcelConfig.java                 # Konfigurace cesty k sešitu a názvů spárovaných listů
│   ├── StockDataLoader.java             # Načítání tržních dat a tvorba HashMap indexu
│   ├── TargetPricesAnalysis.java        # Hlavní analytická logika vyhodnocení cílových cen
│   ├── TargetPricesApp.java             # Vstupní bod aplikace a řízení běhu analýzy
│   ├── TargetPricesLoader.java          # Načítání cílových cen do paralelních polí
│   └── Utils.java                       # Pomocné metody pro Apache POI a práci s kalendářními daty
├── pom.xml                              # Konfigurace Mavenu a závislostí (Apache POI)
└── README.md                            # Dokumentace práce
```

</details>

#### Předpoklady hodnocení

Samotná analýza cílových cen poté vycházela z následujících pravidel:

- **Platnost doporučení a ošetření chybějících obchodních dnů:** U všech cílových cen byla předpokládána platnost 12 měsíců od data vydání a byl stanoven tzv. cílový den. Pokud počáteční nebo cílový den nebyl v tržních datech nalezen (z důvodu víkendu, státního svátku či odstranění chybného záznamu), byl pro každý z nich nezávisle použit nejbližší následující obchodní den.

- **Klasifikace cílových cen:** Cílové ceny byly na základě porovnání s otevírací cenou dané akcie v den vydání (příp. v nejbližší následující obchodní den) klasifikovány jako očekávaný růst (vyšší než otevírací cena), nebo pokles (nižší než otevírací cena). Shodné případy (přibližně 0,25 % dat) byly z analýzy vyřazeny pro nejednoznačné očekávání analytika.

- **Dividendy, poplatky a daně:** Pro zajištění objektivního hodnocení cílových cen byly zohledněny pouze tržní ceny akcií. Výplaty dividend, poplatky z uskutečněných obchodů ani daně nebyly do výpočtů zahrnuty.

#### Sledované metriky

Na základě výše uvedených předpokladů byla hodnocena celková úspěšnost, přesnost i přínos pro drobné investory pomocí následujících metrik:

1. **Míra úspěšnosti (*Hit Rate*) a doba dosažení**
   
   Procentuální podíl úspěšně dosažených (naplněných) cílových cen ze všech hodnocených doporučení. Za úspěch bylo považováno, pokud daný cenový extrém během období platnosti dosáhl stanovené cílové ceny nebo ji překročil, a to v závislosti na očekávaném směru:
   
   - **očekávaný růst:** denní maximum dosáhlo cílové ceny nebo ji překročilo,
   - **očekávaný pokles:** denní minimum kleslo na cílovou cenu nebo pod ni.
   
   Zároveň byl zaznamenán počet kalendářních dnů potřebných k prvnímu dosažení, přičemž při nedosažení cílové ceny byla uvedena celková délka období platnosti.

2. **Úspěšnost predikce směru (*Directional Accuracy*)**
   
   Procentuální podíl správně predikovaných směrů vývoje akciového kurzu ze všech hodnocených doporučení, bez ohledu na dosažení samotné cílové ceny. Za úspěch bylo považováno, pokud zavírací cena akcie na konci období platnosti odpovídala očekávanému směru vývoje oproti otevírací ceně v den vydání, tj.:
   
   - **očekávaný růst:** zavírací cena akcie na konci platnosti cílové ceny byla vyšší než otevírací cena v den vydání doporučení,
   - **očekávaný pokles:** zavírací cena akcie na konci platnosti cílové ceny byla nižší než otevírací cena v den vydání doporučení.

3. **Přesnost cílových cen (chyba predikce $e_i$)**
   
   Přesnost cílových cen byla posuzována vůči ideálním hodnotám z pohledu akciových analytiků, tj. maximální či minimální dosažené ceně akcie v období platnosti daného doporučení. Konkrétně byla vyhodnocena jako procentuální odchylka cílové ceny od dosažených cenových extrémů (vztažená k cílové ceně), a to v závislosti na očekávaném směru vývoje kurzu akcie:
   
   - **očekávaný růst:** odchylka cílové ceny od nejvyšší dosažené ceny akcie během platnosti,
     
     <details>
     <summary>Matematický zápis</summary>
     
     $$
     e_i = \left(\frac{P_{\text{max},i} - TP_i}{TP_i}\right) \cdot 100
     $$
     
     kde:
     
     - $e_i$ je chyba predikce v procentech pro $i$-tou cílovou cenu,
     - $P_{\text{max},i}$ je maximální dosažená cena akcie v období platnosti $i$-té cílové ceny,
     - $TP_i$ je $i$-tá cílová cena.
     
     </details>
   
   - **očekávaný pokles:** odchylka cílové ceny od nejnižší dosažené ceny akcie během platnosti.
     
     <details>
     <summary>Matematický zápis</summary>
     
     $$
     e_i = \left(\frac{TP_i - P_{\text{min},i}}{TP_i}\right) \cdot 100
     $$
     
     kde:
     
     - $e_i$ je chyba predikce v procentech pro $i$-tou cílovou cenu,
     - $TP_i$ je $i$-tá cílová cena,
     - $P_{\text{min},i}$ je minimální dosažená cena akcie v období platnosti $i$-té cílové ceny.
     
     </details>
   
   Výsledné znaménko chyby predikce poté určuje charakter odhadu, kdy kladné hodnoty poukazují na příliš konzervativní přístup (cílová cena byla překonána, aniž by byl využit celý potenciál pohybu kurzu), zatímco záporné značí přehnaně optimistický či pesimistický odhad (cílová cena nebyla dosažena). V ideálním případě by se tato hodnota měla blížit nule.

4. **Pohled drobných investorů ($R_{\text{exp},i}$, $R_{\text{real},i}$, $D_i$)**
   
   V závěrečné části práce byl hodnocen praktický přínos cílových cen pro drobné investory, a to porovnáním skutečného výnosu investora s očekávaným výnosem analytika. Oba výnosy se odvíjely od otevírací ceny akcie v den vydání doporučení. Pokud byla cílová cena dosažena, skutečný výnos odpovídal očekávanému; v opačném případě byla pozice uzavřena poslední den platnosti doporučení za zavírací cenu (opět v závislosti na očekávaném směru vývoje):
   
   - **očekávaný růst:** investor nakoupil akcii za její otevírací cenu a prodal ji při dosažení cílové ceny, popř. za zavírací cenu na konci období platnosti daného doporučení,
     
     <details>
     <summary>Matematický zápis</summary>
     
     Při dosažení cílové ceny:
     
     $$
     R_{\text{exp},i} = R_{\text{real},i} = \left(\frac{TP_i - P_{\text{open},i}}{P_{\text{open},i}}\right) \cdot 100
     $$
     
     Případně při nedosažení cílové ceny:
     
     $$
     R_{\text{real},i} = \left(\frac{P_{\text{close},i} - P_{\text{open},i}}{P_{\text{open},i}}\right) \cdot 100
     $$
     
     kde:
     
     - $R_{\text{exp},i}$ je očekávaný výnos z $i$-té investice v procentech,
     - $R_{\text{real},i}$ je skutečný výnos z $i$-té investice v procentech,
     - $TP_i$ je $i$-tá cílová cena,
     - $P_{\text{open},i}$ je otevírací cena akcie prvního dne období platnosti $i$-té cílové ceny,
     - $P_{\text{close},i}$ je zavírací cena akcie posledního dne období platnosti $i$-té cílové ceny.
     
     </details>
   
   - **očekávaný pokles:** investor si akcii vypůjčil a prodal za její otevírací cenu, následně ji zpětně nakoupil a vrátil při dosažení cílové ceny, popř. za zavírací cenu na konci období platnosti daného doporučení.
     
     <details>
     <summary>Matematický zápis</summary>
     
     Při dosažení cílové ceny:
     
     $$
     R_{\text{exp},i} = R_{\text{real},i} = \left(\frac{P_{\text{open},i} - TP_i}{P_{\text{open},i}}\right) \cdot 100
     $$
     
     Případně při nedosažení cílové ceny:
     
     $$
     R_{\text{real},i} = \left(\frac{P_{\text{open},i} - P_{\text{close},i}}{P_{\text{open},i}}\right) \cdot 100
     $$
     
     kde:
     
     - $R_{\text{exp},i}$ je očekávaný výnos z $i$-té investice v procentech,
     - $R_{\text{real},i}$ je skutečný výnos z $i$-té investice v procentech,
     - $TP_i$ je $i$-tá cílová cena,
     - $P_{\text{open},i}$ je otevírací cena akcie prvního dne období platnosti $i$-té cílové ceny,
     - $P_{\text{close},i}$ je zavírací cena akcie posledního dne období platnosti $i$-té cílové ceny.
     
     </details>
   
   Následně byl vyhodnocen rozdíl mezi očekávaným a skutečným výnosem v procentních bodech ($D_i = R_{\text{exp},i} - R_{\text{real},i}$). Při dosažení cílové ceny je tento rozdíl nulový, zatímco při jejím nedosažení udává, o kolik procentních bodů skutečný výnos zaostal za očekáváním.

> **Poznámka:** Program kromě výše uvedených metrik vypočítává a do výstupního CSV exportuje i další doplňkové ukazatele – konkrétně počet obchodních dnů, absolutní výnosy a absolutní odchylky, relativní rozdíl mezi očekávaným a skutečným výnosem, anualizované výnosy (na 365denní bázi), průměrné otevírací a zavírací ceny, data dosažení cenových extrémů a volatilitu akcie v období platnosti. Tyto ukazatele však nakonec nebyly v samotné práci využity.  

## Výsledky analýzy

Celkem bylo vyhodnoceno 4 122 cílových cen, přičemž výsledky jsou rozděleny do tří oblastí: celková úspěšnost, přesnost a pohled drobných investorů. Souhrnné metriky jsou značně ovlivněny titulem ERSTE, který představuje \~57 % vzorku, zatímco u titulu TABAK bylo po transformaci k dispozici pouze 50 záznamů. Jeho výsledky je proto třeba interpretovat s určitou rezervou.

### Úspěšnost cílových cen

Z níže uvedených výsledků (Tab. 1) je nejprve patrný značný optimismus analytiků, kdy u 78,02 % všech cílových cen očekávali růst ceny akcie. Nejvýraznější byl tento trend u titulů KB (87,20 %) a VIG (80,06 %), zatímco u ČEZ (68,85 %) a TABAK (70,00 %) byl podíl růstových odhadů o něco nižší. I přes převahu pozitivních očekávání dosáhla celková míra úspěšnosti 60,99 % (2 514 ze 4 122 cílových cen), přičemž tento výsledek silně táhne dominantní ERSTE (64,18 %). Bez ní by souhrnná úspěšnost u zbývajících čtyř titulů klesla na 56,74 % a úspěšnost zachycení směru z celkových 57,71 % na 55,72 %.

**Tab. 1: Souhrnný přehled úspěšnosti cílových cen**

| Akciový titul | Počet cílových cen | Očekávaný růst | Míra úspěšnosti | Zachycení směru |
|:------------- | ------------------:| --------------:| ---------------:| ---------------:|
| **ČEZ**       | 581                | 68,85 %        | 54,04 %         | 51,64 %         |
| **ERSTE**     | 2 356              | 77,93 %        | 64,18 %         | 59,21 %         |
| **KB**        | 508                | 87,20 %        | 55,31 %         | 57,09 %         |
| **TABAK**     | 50                 | 70,00 %        | 68,00 %         | 50,00 %         |
| **VIG**       | 627                | 80,06 %        | 59,49 %         | 58,85 %         |
| **Celkem**    | **4 122**          | **78,02 %**    | **60,99 %**     | **57,71 %**     |

Při pohledu na časové rozložení dosažených cílových cen (z celkových 2 514 případů) je patrné, že k jejich naplnění dochází převážně brzy po vydání (Obr. 3). Během prvních 30 kalendářních dnů se naplnilo již 35,60 % všech úspěšných cílových cen, do 90 dnů 58,39 % a během prvního pololetí 80,07 %. Naopak v poslední čtvrtině roku, tedy po více než 270 dnech, došlo k dosažení pouze 8,19 % případů. Tento průběh je patrný napříč hlavními tituly, přičemž v kombinaci se slabým odhadem ročního směru z Tab. 1 naznačuje, že cílové ceny v praxi spíše reflektují aktuální tržní situaci než budoucí vývoj akciových kurzů.

**Obr. 3: Časové rozložení dosažených cílových cen (n = 2 514)**

![Časové rozložení dosažených cílových cen](img/frekvence_dosazeni.png)

### Přesnost cílových cen

V rámci analýzy přesnosti byla cílová cena při očekávaném růstu porovnávána s maximální cenou akcie dosaženou během roční platnosti doporučení, při očekávaném poklesu pak s cenou minimální. Kladná odchylka tedy značí dosažení a překonání cílové ceny, zatímco záporná vyjadřuje, že během sledovaného období dosažena nebyla. Z popisných statistik (Tab. 2) je patrné, že i při tomto srovnání vykazují odhady značnou proměnlivost se směrodatnou odchylkou 19,25 % při průměru 7,20 % a mediánu 4,31 %. Zatímco u titulů KB (15,18 %) a VIG (15,00 %) jsou odchylky o něco vyrovnanější, u ERSTE (20,53 %) a ČEZ (20,42 %) směrodatná odchylka přesahuje 20 % (u TABAK jen 7,76 %, ovšem při malém vzorku). Celkové výsledky navíc zahrnují výrazné extrémy na obě strany, a to od nedosažení cílové ceny o 87,18 % u ERSTE až po její překonání o 103,14 % u ČEZ.

**Tab. 2: Analýza přesnosti cílových cen (n = 4 122)**

| Akciový titul | Průměr     | Medián     | Směr. odch. | Min.         | Max.         |
|:------------- | ----------:| ----------:| -----------:| ------------:| ------------:|
| **ČEZ**       | 6,10 %     | 1,48 %     | 20,42 %     | -32,53 %     | 103,14 %     |
| **ERSTE**     | 9,43 %     | 7,32 %     | 20,53 %     | -87,18 %     | 98,10 %      |
| **KB**        | 4,33 %     | 2,05 %     | 15,18 %     | -34,98 %     | 84,89 %      |
| **TABAK**     | 3,47 %     | 3,04 %     | 7,76 %      | -15,12 %     | 27,40 %      |
| **VIG**       | 2,50 %     | 2,96 %     | 15,00 %     | -50,73 %     | 55,84 %      |
| **Celkem**    | **7,20 %** | **4,31 %** | **19,25 %** | **-87,18 %** | **103,14 %** |

Nízkou přesnost odhadů potvrzuje i samotné rozložení odchylek do jednotlivých pásem (Obr. 4). V nejužším intervalu -5 % až +5 % se nacházela pouze čtvrtina všech cílových cen (25 %) a při rozšíření na -10 % až +10 % vzrostl tento podíl jen na 46 %. Více než polovina odhadů (54 %) se tak od ročního maxima či minima odchýlila o více než 10 %, přičemž ve 38 % případů byla zaznamenána kladná odchylka nad +10 % a v 16 % případů záporná odchylka pod -10 %. Převaha kladných odchylek přitom souvisí především s hodnocením vůči ročním extrémům, které nelze v praxi predikovat.

**Obr. 4: Distribuce přesnosti cílových cen (n = 4 122)**

![Distribuce přesnosti cílových cen](img/presnost.png)

### Cílové ceny z pohledu drobných investorů

Na základě obchodní strategie popsané v metodice byl průměrný skutečný výnos téměř 4× nižší, než analytici očekávali. Konkrétně byl oproti očekávaným 17,87 % o 13,03 p. b. nižší a dosáhl pouze 4,84 % (Tab. 3). Celkový výsledek byl ovšem zásadně tažen vzhůru titulem ERSTE, u něhož dosáhl průměrný výnos 7,78 % (medián 7,39 %, maximum 107,59 %), zatímco u všech ostatních titulů zůstal pod 3,5 %. Nejhůře dopadla doporučení u ČEZ s jediným záporným průměrným skutečným výnosem -0,90 %. Jen mírně nad nulou na úrovni 0,82 % skončila u KB, kde zároveň vykázala nejvyšší kolísavost se směrodatnou odchylkou 25,28 %. Mírný průměrný zisk přinesla u VIG i TABAK, u něhož byla zaznamenána nejnižší směrodatná odchylka 7,02 % i nejmenší rozdíl oproti očekávání ve výši 4,34 p. b. Celkový medián 5,57 % navíc převyšuje průměr, což spolu s vysokou směrodatnou odchylkou 20,88 % svědčí o značném rozptylu výnosů a citelném dopadu hlubších ztrát.

**Tab. 3: Porovnání očekávaných a skutečných výnosů (n = 4 122)**

| Akciový titul | Očekávaný výnos (Ø) | Skutečný výnos (Ø) | Rozdíl (p. b.) | Medián     | Směr. odch. | Min.         | Max.         |
|:------------- | -------------------:| ------------------:| --------------:| ----------:| -----------:| ------------:| ------------:|
| **ČEZ**       | 14,18 %             | -0,90 %            | 15,08          | 2,84 %     | 17,67 %     | -80,48 %     | 59,10 %      |
| **ERSTE**     | 20,36 %             | 7,78 %             | 12,58          | 7,39 %     | 21,04 %     | -62,78 %     | 107,59 %     |
| **KB**        | 15,59 %             | 0,82 %             | 14,78          | 4,32 %     | 25,28 %     | -84,84 %     | 82,36 %      |
| **TABAK**     | 7,71 %              | 3,37 %             | 4,34           | 2,26 %     | 7,02 %      | -14,24 %     | 15,26 %      |
| **VIG**       | 14,63 %             | 2,51 %             | 12,12          | 4,74 %     | 17,63 %     | -53,51 %     | 50,62 %      |
| **Celkem**    | **17,87 %**         | **4,84 %**         | **13,03**      | **5,57 %** | **20,88 %** | **-84,84 %** | **107,59 %** |

*Pozn.: Sloupce Medián, Směr. odch., Min. a Max. se vztahují ke skutečně realizovanému výnosu.*

Ze zdrojových dat dále vyplývá, že 74,38 % všech doporučení skončilo v zisku, přičemž kladný výnos přinesla i část nenaplněných. Nízký celkový průměrný výnos je přesto dán především tím, že přibližně polovina doporučení (50,51 %) končí v pásmu 0 % až +15 %, zatímco zhruba čtvrtina případů bez zisku výsledek podstatně sráží, přičemž nejhlubší propad (-84,84 % u KB) je pravděpodobně ovlivněn nekorigovaným štěpením akcií (viz [Limity a omezení](#limity-a-omezení)). Rozložení po jednotlivých titulech (Obr. 5) pak ukazuje patrné rozdíly: u ERSTE připadlo 30 % případů na zisk nad +15 % a pouze 23 % na ztrátu či nulový výnos, kdežto u ČEZ skončilo bez zisku 37 % a u KB 30 % doporučení (9 % ze všech případů KB se ztrátou nad 30 %). U TABAK skončilo 76 % případů v pásmu 0 % až +15 %, přičemž všechny výsledky zůstaly v úzkém rozpětí -14,24 % až +15,26 %. S ohledem na pouhých 50 cílových cen však tento výsledek nelze zobecňovat. Vysokou míru rizika potvrzuje také dodatečný výpočet pro 1 608 nenaplněných doporučení, u nichž skutečný výnos za očekávaným zaostal v průměru o 33,41 p. b.¹ Z pohledu drobného investora tak cílové ceny představují spíše doplňkový podklad pro investiční rozhodování než samostatnou strategii, neboť při nedosažení stanovené cílové ceny přinášejí značné riziko ztráty.

**Obr. 5: Distribuce skutečných výnosů z obchodování na základě cílových cen (n = 4 122)**

![Distribuce skutečných výnosů](img/skutecne_vynosy.png)

> **Poznámka¹:** Průměrná odchylka 33,41 p. b. u 1 608 nenaplněných doporučení odpovídá průměrnému rozdílu mezi očekávaným a skutečným výnosem celého souboru přepočtenému na jedno nenaplněné doporučení (`13,03 × 4 122 / 1 608 ≈ 33,40 p. b.`; dle Tab. 1 a Tab. 3; rozdíl 0,01 p. b. je dán zaokrouhlením).

## Limity a omezení

Přestože analýza pokrývá více než desetileté období, při interpretaci jejích závěrů je nutné zohlednit několik datových omezení a metodických zjednodušení, která mohou ovlivnit praktickou přenositelnost zjištění:

- **Struktura a rozsah datového vzorku:** Z důvodu omezené nabídky likvidních titulů a dostupnosti historických dat na českém trhu bylo do analýzy zahrnuto pouze pět hlavních titulů. Souhrnné výsledky jsou navíc silně ovlivněny dominantní ERSTE (\~57 % vzorku), zatímco u TABAK zůstalo jen 50 doporučení.

- **Transformace a filtrace vstupních dat:** Tržní (OHLC) i cílové ceny byly převedeny na celá čísla, přičemž vzhledem k již omezené desetinné přesnosti zdrojových dat mohly vznikat jen nepatrné odchylky. Dále byly odstraněny řádky s chybou konverze, nulovými OHLC cenami či chybějící hodnotou *Open* a také doporučení ve stavu *„V revizi“* (prázdné hodnoty ve sloupci *Change* byly nahrazeny nulou). Zároveň deduplikace doporučení probíhala podle data, aktuálního doporučení a cílové ceny bez rozlišení investiční společnosti. Výjimečně tak mohla být vyřazena shodná doporučení od odlišných analytických domů.

- **Štěpení akcií u KB:** V datech nebylo ošetřeno štěpení akcií KB v poměru 1:5, které proběhlo 12. 5. 2016. Dodatečné šetření ukázalo, že některá doporučení již s tímto štěpením pracovala s předstihem, přičemž v kritickém okně se nacházelo 38 z 508 doporučení KB (\~7,5 %). Oprava byla provedena až v navazujícím [projektu v Pythonu](https://github.com/petachrz/typologie-financnich-analytiku-bcpp), kde byly ceny KB před štěpením (OHLC i cílové ceny) a ukazatele úspěšnosti 38 doporučení v kritickém okně přepočteny.

- **Zjednodušení obchodní strategie:** Simulace jednotlivých obchodů předpokládala otevření pozice za otevírací cenu akcie v den vydání doporučení (resp. v nejbližší následující obchodní den), přestože v praxi mohlo být zveřejněno až v průběhu dne či po uzavření burzy. Současně počítala s výstupem přesně na cílové ceně, nebo při jejím nenaplnění za zavírací cenu na konci roční platnosti, a u očekávaných poklesů využívala pro drobné investory hůře dostupný prodej nakrátko. Dále uvažovala souběžně otevřené pozice bez omezení kapitálu a nezohledňovala poplatky z obchodů, dividendy ani daně, které by skutečný výnos značně ovlivnily.

- **Absence srovnání s benchmarkem:** Průměrný skutečný výnos (4,84 % na obchod) nebyl porovnán s vývojem tržního indexu, strategií *buy-and-hold* ani s bezrizikovou úrokovou sazbou za srovnatelné období. Bez tohoto srovnání a bez rizikového očištění tak nelze jednoznačně posoudit, zda investiční doporučení přinášejí investorům skutečnou výhodu oproti běžným tržním alternativám.

## Navazující projekty

Výsledky této práce byly dále využity ve dvou samostatných projektech:

- **[Úspěšnost investičních doporučení na BCPP (Power BI)](https://github.com/petachrz/powerbi-uspesnost-investicnich-doporuceni)**  
  Interaktivní report, který převádí původní plochý dataset do relačního datového modelu a umožňuje sledovat úspěšnost, přesnost i výnosnost doporučení v čase. Skládá se ze tří stránek (celková úspěšnost, přesnost a doba dosažení, očekávané vs. skutečné výnosy) a umožňuje filtrovat podle akciového titulu, stavu naplnění, vydavatelské společnosti a časového okna. Repozitář obsahuje náhledy všech tří stránek reportu, schéma datového modelu i krátké video s ukázkou interaktivity (zdrojový soubor ani živý report nejsou s ohledem na licenční podmínky dat zveřejněny).

- **[Typologie chování finančních analytiků při vydávání investičních doporučení na BCPP (Python, Jupyter Notebook)](https://github.com/petachrz/typologie-financnich-analytiku-bcpp)**  
  Hlubší kvantitativní analýza původních výsledků, kde namísto jednotlivých doporučení jsou hodnoceny samotné analytické domy pomocí shlukové analýzy (K-Means) a neparametrických statistických testů. U 30 kvalifikovaných vydavatelů identifikuje čtyři behaviorální profily. Testy však u žádného z nich neprokázaly statisticky významně vyšší přesnost predikce, a tedy ani informační výhodu pro investory.

---

**Zdroje:**

- Chrz, P. (2025). *Spolehlivost cílových cen a investičních doporučení* [Bakalářská práce, Západočeská univerzita v Plzni]. Digitální knihovna ZČU (DSpace). https://hdl.handle.net/11025/66098
- Patria. (n.d.). *Akcie online*. Dostupné 13. 3. 2025 z https://www.patria.cz/akcie/online/cz.html
