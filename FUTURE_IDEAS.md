# Przyszłe pomysły na rozwój gry (offline / cosy)

## Stan po wersji 1.2.0

- Dostępne są zamówienia wieloproduktowe i lista własnych liścików.
- Strzałka w nagłówku cofa ostatnie przesunięcie, połączenie lub usunięcie. Kolejna zmiana planszy albo profilu zastępuje lub unieważnia cofnięcie. Zamknięcie aplikacji usuwa historię cofania.
- Po osiągnięciu celu wynik jest już ustalony. Na mapie można dotknąć ukończonego etapu i poprawić rekord. Powtórka ma własną planszę, darmową energię i nie zmienia portfela. Wyjście kończy próbę.
- W ustawieniach pod przyciskiem „i” można włączyć muzykę i tryb Zen, wyłączyć podpowiedzi po 10 sekundach i przenieść zapis przez plik JSON. Kopia zawiera prywatne liściki w jawnym tekście. Import zastępuje wszystkie światy i portfel. Ustawienia urządzenia zostają lokalne.
- Zen wyłącza koszt energii generatora. Nadal obowiązują koszty monet i czas działania biedronki oraz bańki. Wydłużenie ich działania pozostaje pomysłem do sprawdzenia.
- Encyklopedia zlicza wyniki łączenia w danym świecie od wersji 1.2. Nie odtwarza liczników sprzed aktualizacji.

Najbliższy pomysł do prototypowania w 1.3 to historia Babci Zosi „Niedzielny obiad”. Trzy kolejne dostawy marchewek, czosnku i pomidorów mogłyby odblokować pamiątkowy przepis. Kolejne kroki to historie innych klientów, zwierzęta, piekarnia i wspólne miasteczko.

## Pierwotna lista pomysłów

Poniżej zebrano pomysły na kolejne rozszerzenia gry **Warzywniak**, które idealnie sprawdzą się w trybie 100% offline — zarówno w domu, jak i podczas długich lotów czy podróży.

---

## 1. Nowe przytulne światy i motywy sezonowe
- **Piekarnia pod Złotym Rogalikiem**: 12 poziomów wypieków (mąka → zakwas → bułeczka → rogalik → tarta owocowa → tort weselny) z ciepłą paletą miodu i masła.
- **Domowa Biblioteczka z Herbatą**: 12 poziomów (listek herbaty → filiżanka → zakładka → pamiętnik → lampka stołowa → przytulny kącik czytelniczy).
- **Wiosenna Pasieka & Jesienny Las**: kolejne tematyczne plansze z delikatnym sezonowym wyróżnieniem w kalendarzu (wiosna / jesień).
- **Mini-wydarzenia offline**: np. weekendowe lub etapowe karty „Złoty Zbiór”, które premiują określony poziom przedmiotów dodatkowymi monetami.

## 2. Rozbudowa mechanik planszy i pomocników
- **Złoty Motylek / Pszczółka**: odpowiednik biedronki, który przy połączeniu podwaja punkty postępu etapu z danego ruchu.
- **Przycisk „Przetasuj otwarte pola”**: jednorazowy bonus za monety lub za obejrzenie karty etapu, zmieniający ułożenie przedmiotów na polach `OPEN`.
- **Podwójne zamówienia (Zestawy)**: okazjonalne zlecenia wymagające dwóch różnych przedmiotów naraz (np. kawa + makaronik w Kociej Kawiarni) z wyższą nagrodą.
- **Delikatna podpowiedź po bezczynności**: subtelne pulsowanie pasującej pary po ok. 10 sekundach bez ruchu (z opcją wyłączenia w ustawieniach).

## 3. Personalizacja i tryb prezentowy dla Narzeczonej
- **Księga Wspomnień / Pocztówki z Podróży**: ilustrowane pocztówki odblokowywane po ukończeniu 15 etapów w każdym ze światów, z miejscem na krótką dedykację.
- **Własna kolekcja wielu liścików**: możliwość zapisania całej listy spersonalizowanych liścików miłosnych (zamiast jednego), losowanych bez powtórzeń podczas kolejnych zamówień ❤️.
- **Tryb Zen / Relaks (bez presji)**: opcjonalny przełącznik w ustawieniach wyłączający znikanie Biedronki i Magicznej Bańki po określonej liczbie ruchów.

## 4. Oprawa audiowizualna i nastrój
- **Proceduralna muzyka pozytywkowa**: cicha, kojąca melodia w tle generowana lokalnie (bez plików sieciowych), sterowana osobnym przełącznikiem obok SFX.
- **Subtelne efekty pogodowe na tle planszy**: powolnie opadające płatki róż w *Kwiaciarni Różanej*, śnieżynki w *Świątecznej Pracowni* i unosząca się para w *Kociej Kawiarni*.
- **Personalizacja ramek i plecaka**: możliwość wyboru wyglądu stolika / obrusa w sklepie dekoracji.

## 5. Jakość życia (QoL) i bezpieczeństwo zapisu
- **Cofnij ostatni ruch (Undo 1x)**: szybka przycinka w rogu planszy pozwalająca cofnąć przypadkowe usunięcie lub połączenie przedmiotu.
- **Encyklopedia Odkryć (Katalog)**: podgląd wszystkich 48 przedmiotów (4 światy × 12 poziomów) wraz z krótkimi, zabawnymi opisami i licznikiem ile razy dany przedmiot został stworzony.
- **Eksport i import zapisu offline (JSON / kod)**: bezpieczne przeniesienie postępów, monet, dekoracji i liścików na nowy telefon bez internetu.
