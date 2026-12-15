# Warzywniak — plan przebudowy graficznej

Punktem odniesienia jest Kwiaciarnia Różana w lokalnej wersji 1.3.0. Celem jest spójna oprawa czterech światów, od planszy po najmniejsze okno potwierdzenia. Plan dotyczy wyłącznie warstwy wizualnej.

## Stan na 15 grudnia 2026

Pierwszy przegląd Kwiaciarni obejmuje sześć plansz, trzy warianty fotela i czternaście okien w dzień i w nocy. Do porównania użyto emulatora 720 × 1600 i przykładowego stanu gry. Test FlowerVisualTest z argumentem instrumentacji `screens=true` zapisuje 46 obrazów PNG w zewnętrznym katalogu pamięci podręcznej aplikacji. Obrazy wymagają oceny wzrokowej.

W sklepie, plecaku i kole fortuny powiększono ilustracje lub zmieniono oprawę nagród. Pozostałe okna uwzględniono w przeglądzie. Nadal trzeba sprawdzić inne rozmiary ekranów, większe czcionki i pozostałe zestawy dekoracji.

## 1. Dopracować Kwiaciarnię jako wzór

- [ ] **Plansza.** Powiększyć portrety klientów i ilustracje produktów w zamówieniach. Ograniczyć liczbę konkurujących złotych obwódek. Najmocniej wyróżnić gotową dostawę, zaznaczoną parę i generator.
- [x] **Pola.** Przygotować ceramiczne kafelki z delikatnym światłem na krawędzi. Odróżnić pola otwarte, częściowo zablokowane i zakryte również kształtem znaku. Sprawdzić, czy kłódka i licznik nie zasłaniają przedmiotu.
- [ ] **Dolna lada.** Ujednolicić skalę plecaka, sklepu, konewki, wystroju i koła. Uspokoić tło bezpośrednio pod podpisami. Pozostawić konewkę największą.
- [x] **Wnętrze.** Dodać cienie pod fotelem i dywanem, wyrównać punkty zawieszenia lampy i kosza. Sprawdzić, czy kot leży na siedzisku każdego z trzech foteli.
- [ ] **Noc.** Zostawić ciepłe światło lamp, chłodniejsze szyby i spokojne tło. Zachować rozpoznawalny kolor mebli, czytelność cen i kontrast napisów.

**Materiał do akceptacji** — ta sama plansza 6×6 i 9×9 w dzień i w nocy oraz dwa ujęcia wnętrza z identycznym wyposażeniem. Pokazać rzeczywiste zrzuty obok makiet, w skali ekranu telefonu.

## 2. Ujednolicić wszystkie okna

Wspólne dla gry pozostają krój i hierarchia napisów, światło padające z góry, kształt ram, położenie zamknięcia i wygląd przycisków. Każdy świat otrzymuje własny ornament, materiał szyldu i paletę. Jasna powierzchnia pod tekstem w nocy powinna być przygaszona.

| Widok | Prace graficzne | Co sprawdzić |
|---|---|---|
| Sklep i zakładki | Ilustrowane półki, większe ikony, wspólne plakietki cen i poziomów | Dwie waluty, brak środków, maksymalny poziom, aktywna dekoracja |
| Plecak i podgląd przedmiotu | Wyściełane przegródki, subtelne oznaczenia pustych miejsc, spójne miniatury receptur | Pusty i pełny plecak, joker, nieodkryty produkt |
| Koło fortuny | Wypukła obręcz z lampkami, ilustracje nagród, wyraźny wskaźnik i ozdobna podstawa | Czytelność wszystkich ośmiu pól podczas postoju i po obrocie |
| Opcje, przewodnik, import i aktualizacje | Jednolite przełączniki, suwak, pola tekstowe, ostrzeżenia i nagłówki sekcji | Długie opisy po polsku, większa czcionka, przewijanie, klawiatura |
| Wybór świata, mapa i powtórki | Ilustrowane miniatury lokali, znaki rozdziałów, wspólne gwiazdki | Rozróżnienie bieżącego, ukończonego i zamkniętego etapu |
| Osiągnięcia, wspomnienia i liściki | Album z papierową fakturą, koperty, medaliony i subtelne zdobienia | Długa dedykacja, odebrana nagroda, pusta kolekcja |
| Energia, bańka, usuwanie i potwierdzenia | Małe ramki w tym samym stylu, czytelna ikona działania i koszt | Wyraźne rozróżnienie zakupu, anulowania i usunięcia |
| Nagrody etapowe i oba finały | Ilustrowane trofeum, gwiazdki i motyw właściwego świata | Jedna i trzy gwiazdki, ostatni produkt, etap 50 |

**Materiał do akceptacji** — najpierw zestawienie sklepu, plecaka, koła i opcji w obu porach dnia. Następnie przegląd pozostałych okien. Na każdym zrzucie sprawdzić, czy ozdoby nie wchodzą na tekst i przyciski.

## 3. Przygotować osobną oprawę pozostałych światów

| Kolejność | Świat | Dzień i noc | Motywy wnętrza i interfejsu |
|---|---|---|---|
| 1 | Warzywniak | Słoneczny targ z pasiastą markizą, wieczorem bursztynowe lampki | Jasne drewno, skrzynki, zielone liście, wiklinowy koszyk, osobny wygląd szklarni |
| 2 | Kocia Kawiarnia | Kremowe światło przy oknie, wieczorem miedziane lampy i granat za szybą | Orzechowe drewno, porcelana, łapki, ekspres, miękkie poduszki |
| 3 | Świąteczna Pracownia | Śnieżny poranek, wieczorem blask kominka i światełka za oknem | Ciemna zieleń, czerwony aksamit, mosiądz, gałązki świerku i worek prezentów |

Dla każdego świata wykonać po kolei:

1. Zestawić makietę planszy, wnętrza i sklepu obok Kwiaciarni. Pokazać oba oświetlenia.
2. Po akceptacji przygotować tła, osobne elementy wystroju, szyldy, generator i 12 ilustracji produktów. Razem pozostaje 36 produktów w trzech światach.
3. Zastosować te same ilustracje na planszy, w zamówieniach, plecaku, sklepie i encyklopedii. Sprawdzić kontury produktów w najmniejszym rozmiarze.
4. Przejrzeć wszystkie okna z tabeli. Usunąć przypadkowe elementy Kwiaciarni, np. róże na kole i fotel z kwiaciarni na przycisku wystroju innego świata.
5. Pokazać zrzuty z telefonu przed rozpoczęciem następnego świata.

## 4. Zachować ten sam wystrój przez całą dobę

**Pora dnia zmienia oświetlenie. Gracz wybiera wyposażenie.** Każdy wymienny element ma jedną ilustrację bazową używaną w obu porach dnia. W tle mogą znajdować się stałe elementy architektury. Wymienne przedmioty rysujemy osobno. Cień, odblask i poświata mogą się zmieniać bez zmiany modelu, wzoru, koloru, położenia albo widoczności przedmiotu.

- [x] Porównać dzień i noc z różowym fotelem, turkusową lampą, glicynią i zielonym dywanem. Następnie zmienić tylko fotel i porównać ponownie.
- [ ] Sprawdzić wszystkie 12 wariantów Kwiaciarni oraz dodatki osobno i razem. Wyłączony dodatek nie może pojawiać się na tle po zmroku.
- [ ] Porównać wygląd wybranych przedmiotów w pokoju, miniaturach, na szyldzie i przycisku wystroju. Powtórzyć po zmianie świata i powrocie do gry.

## 5. Końcowy przegląd wizualny

- [x] Sprawdzić układy 6×6, 7×7, 8×8 i 9×9 na etapach 1, 6, 13 i 31. Dodatkowo obejrzeć szklarnię na etapie 21 oraz ostatni etap.
- [ ] Porównać mały i duży telefon, domyślną i powiększoną czcionkę, jasny i nocny wariant. Sprawdzić paski systemowe, długie nazwy, ceny oraz pełną planszę.
- [ ] Dopracować subtelne animacje światła, liści, połączenia i odbioru nagrody. Efekty nie mogą zasłaniać celu ruchu ani utrudniać odczytu kolejnego zamówienia.
- [ ] Przygotować końcową galerię porównawczą czterech światów. Każdy świat powinien być rozpoznawalny po samym wnętrzu i szyldzie, a wspólne przyciski powinny pozostawać w tych samych miejscach.

## Kocia Kawiarnia · zaakceptowana koncepcja wnętrza

W centrum stoi wyspa z ekspresem. Kanapa biegnie pod oknem, a schody prowadzą na kocią antresolę. Ekspres, kanapa, lampy i drapak mają osobne warstwy. W obu porach dnia gra pobiera te same warianty z profilu. Koty i dodatki zależne od wyboru gracza pozostają oddzielone od tła.

Do oceny pozostają makiety planszy z motywem łapki, półek sklepu, plecaka i koła. Wymiary planszy, pojemność plecaka i nagrody koła wynikają ze stanu gry.

### Propozycja cen do testów

Portfel jest wspólny dla światów. W wersji 1.4.0 pełny zestaw ulepszeń kosztuje 6 110 monet. Wszystkie dodatki i płatne warianty wystroju obu lokali kosztują łącznie 5 500 monet. Te zakupy są jednorazowe.

- Zachować obecne zakupy i podstawowe ceny pomocy. W nowych lokalach zapewnić darmowy wariant każdego elementu.
- W kawiarni zaproponować po dwa płatne warianty w każdej z czterech kategorii za 1 250 i 4 000 monet. Zakup dowolnego wariantu bez wymogu kupienia tańszego. Komplet czterech najdroższych kosztuje 16 000 monet, wszystkie osiem kosztuje 21 000.
- Po skompletowaniu wystroju proponować dobrowolny wieczór tematyczny za 1 500 monet. Przykładowo wieczór jazzowy daje na pięć zamówień specjalne oświetlenie i gości, a po zakończeniu pamiątkową fotografię do albumu. Pokazać efekt, czas trwania i koszt przed potwierdzeniem. Nie zastępować mebli gracza. Bez automatycznego odnawiania i dodatkowych wypłat monet.
- Przed wdrożeniem sprawdzić dochód netto z 30 zamówień na początku i pod koniec kampanii. Porównać liczbę zamówień potrzebnych na zakup i saldo po kolejnych wieczorach. Ceny skalibrować po próbach. Jedno zgłoszenie salda ponad 20 000 monet nie określa typowego dochodu graczy.

### Wersja 1.5.0

Kawiarnia otrzymała 12 ilustracji produktów i 12 wariantów wyposażenia. Ceny z powyższej propozycji dotyczą wyłącznie nowych mebli i sprzętów. Wspólny portfel oraz dotychczasowe ceny w innych lokalach pozostają bez zmian.

Wieczór jazzowy uruchamia się w zakładce Wystrój przyciskiem Jazz. Po piątej dostawie w kawiarni album zapisuje komplet czterech wybranych przedmiotów. Jest 81 różnych zestawów. Powtórzenie zestawu zwiększa licznik wieczorów bez duplikatu w albumie. To wydarzenie wizualne, bez nowej ścieżki dźwiękowej.

Do kolejnych iteracji pozostają pomiary tempa zarabiania, kolekcja kotów, remonty oraz kolekcje sezonowe i ekskluzywne. Przy sprawdzaniu balansu warto osobno porównać graczy zaczynających grę i osoby z pełnymi ulepszeniami.
