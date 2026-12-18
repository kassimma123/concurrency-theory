#set page(
  paper: "a4",
  margin: (x: 2cm, y: 2cm),
  numbering: "1",
)
#set text(lang: "pl", size: 10.5pt)
#set par(justify: true, leading: 0.65em)
#set heading(numbering: "1.")

#align(center)[
  #text(size: 18pt, weight: "bold")[Teoria Współbieżności] \
  #v(0.3em)
  #text(size: 14pt, weight: "semibold")[Zadanie domowe — Sieci Petriego (PIPE2)] \
  #v(0.6em)
  #text(size: 10.5pt)[Autor: Imię i Nazwisko \ Data: #datetime.today().display("[day].[month].[year]")]
]

#v(1em)
#line(length: 100%, stroke: 0.5pt + gray)
#v(0.5em)

= Zadanie 1: Własna maszyna stanów

== Opis modelu
Zaprojektowano prostą maszynę stanów reprezentującą cykliczną pracę zadania w systemie:
- *Miejsca*: `P0` — oczekiwanie (stan początkowy, 1 znacznik), `P1` — przetwarzanie, `P2` — zakończenie.
- *Przejścia*: `T0` (start zadania), `T1` (zakończenie pracy), `T2` (reset do stanu początkowego).
- *Znakowanie początkowe*: $M_0 = (1, 0, 0)$.

Każde przejście ma dokładnie jeden łuk wejściowy i jeden wyjściowy o wadze 1, więc sieć spełnia definicję maszyny stanów.

#grid(
  columns: (1fr, 1fr),
  gutter: 10pt,
  figure(image("img/zad1_siec.png", width: 92%), caption: [Sieć Petriego — Zadanie 1]),
  figure(image("img/zad1_graf.png", width: 95%), caption: [Graf osiągalności — Zadanie 1]),
)

#grid(
  columns: (1.2fr, 0.8fr),
  gutter: 10pt,
  figure(image("img/zad1_niezmienniki.png", width: 95%), caption: [Analiza niezmienników — Zadanie 1]),
  figure(image("img/zad1_state_space.png", width: 95%), caption: [State Space Analysis — Zadanie 1]),
)

== Wyniki analizy i wnioski
- *Graf osiągalności*: zawiera 3 stany tworzące cykl $S_0(1,0,0) stretch(->)^(T_0) S_1(0,1,0) stretch(->)^(T_1) S_2(0,0,1) stretch(->)^(T_2) S_0$.
- *Ograniczoność i bezpieczeństwo*: w każdym miejscu znajduje się maksymalnie 1 znacznik, więc sieć jest 1-ograniczona (bezpieczna; `Bounded: true`, `Safe: true`).
- *Żywotność i zakleszczenia*: każde przejście występuje w grafie i z każdego stanu można dojść do odpalenia dowolnego przejścia. Sieć jest *żywa* i wolna od zakleszczeń (`Deadlock: false`).
- *Niezmienniki*:
  - T-niezmiennik $(T_0, T_1, T_2) = (1, 1, 1)$ wraz z cyklem w grafie potwierdza *odwracalność* sieci.
  - P-niezmiennik $M(P_0) + M(P_1) + M(P_2) = 1$ obejmuje wszystkie miejsca i dowodzi *zachowawczości* (proces znajduje się zawsze w dokładnie jednym stanie).

#pagebreak()

= Zadanie 2: Analiza zadanej sieci

== Opis modelu
Zasymulowano sieć z treści zadania o miejscach `P0, P1, P2, P3`, przejściach `T0, T1, T2` i znakowaniu początkowym $M_0 = (0, 1, 0, 1)$.

#grid(
  columns: (1fr, 1fr),
  gutter: 10pt,
  figure(image("img/zad2_siec.png", width: 90%), caption: [Sieć Petriego — Zadanie 2]),
  figure(image("img/zad2_graf.png", width: 95%), caption: [Graf osiągalności — Zadanie 2]),
)

#grid(
  columns: (1.2fr, 0.8fr),
  gutter: 10pt,
  figure(image("img/zad2_niezmienniki.png", width: 95%), caption: [Analiza niezmienników — Zadanie 2]),
  figure(image("img/zad2_state_space.png", width: 95%), caption: [State Space Analysis — Zadanie 2]),
)

== Wyniki analizy i wnioski
- *Niezmienniki przejść i odwracalność*: jedyny T-niezmiennik to $(T_0, T_1, T_2) = (1, 1, 1)$. Wszystkie przejścia są pokryte dodatnim T-niezmiennikiem — jednokrotne odpalenie przejść (w kolejności $T_1 -> T_2 -> T_0$) przywraca znakowanie początkowe $M_0$. W połączeniu z cyklem w grafie osiągalności oznacza to, że *sieć jest odwracalna*.
- *Graf osiągalności i żywotność*: graf tworzy zamknięty cykl 3 stanów:
  $ S_0(0,1,0,1) stretch(->)^(T_1) S_1(0,0,1,2) stretch(->)^(T_2) S_2(1,0,0,2) stretch(->)^(T_0) S_0. $
  Każde przejście jest osiągalne z dowolnego stanu, a w grafie nie ma stanów bez krawędzi wychodzących (`Deadlock: false`). *Sieć jest żywa*.
- *Ograniczoność*: graf osiągalności jest skończony (brak symbolu $omega$), więc *sieć jest ograniczona* (`Bounded: true`). Maksymalna liczba znaczników wynosi 1 dla `P0, P1, P2` oraz *2 dla miejsca `P3`* (w stanach $S_1$ i $S_2$, co wynika też z P-niezmiennika $M(P_1) + M(P_3) = 2$). Sieć jest więc *2-ograniczona*, ale nie jest bezpieczna (`Safe: false`).

#pagebreak()

= Zadanie 3: Wzajemne wykluczanie dwóch procesów

== Opis modelu
Model przedstawia dwa procesy współdzielące jeden zasób (sekcję krytyczną):
- *Proces 1*: `P0` (poza SK, początkowo 1 znacznik) $stretch(->)^(T_0)$ `P1` (w SK) $stretch(->)^(T_1)$ `P0`.
- *Proces 2*: `P2` (poza SK, początkowo 1 znacznik) $stretch(->)^(T_2)$ `P3` (w SK) $stretch(->)^(T_3)$ `P2`.
- *Wspólny zasób (mutex)*: `P4` (początkowo 1 znacznik) — pobierany przy wejściu (`T0`, `T2`) i zwracany przy wyjściu (`T1`, `T3`).

#grid(
  columns: (1fr, 1fr),
  gutter: 10pt,
  figure(image("img/zad3_siec.png", width: 98%), caption: [Sieć wzajemnego wykluczania — Zadanie 3]),
  figure(image("img/zad3_graf.png", width: 85%), caption: [Graf osiągalności — Zadanie 3]),
)

#grid(
  columns: (1.2fr, 0.8fr),
  gutter: 10pt,
  figure(image("img/zad3_niezmienniki.png", width: 95%), caption: [Analiza niezmienników — Zadanie 3]),
  figure(image("img/zad3_state_space.png", width: 95%), caption: [State Space Analysis — Zadanie 3]),
)

== Znaczenie równań P-niezmienników
Program wyznaczył trzy równania P-niezmienników:
1. $M(P_0) + M(P_1) = 1$ — Proces 1 znajduje się zawsze w dokładnie jednym stanie (poza SK lub w SK).
2. $M(P_2) + M(P_3) = 1$ — analogiczna zasada zachowania stanu dla Procesu 2.
3. *$M(P_1) + M(P_3) + M(P_4) = 1$* — *równanie pokazujące działanie ochrony sekcji krytycznej*.

*Wyjaśnienie*: Ponieważ liczby znaczników są nieujemne, suma równa 1 gwarantuje, że w dowolnym momencie co najwyżej jedno z miejsc `P1, P3, P4` zawiera znacznik. Nie może jednocześnie zachodzić $M(P_1) = 1$ i $M(P_3) = 1$ (suma wyniosłaby co najmniej 2). Gdy jeden proces wchodzi do sekcji krytycznej, zasób `P4` przyjmuje wartość 0 i blokuje wejście drugiego procesu. Potwierdza to 3-stanowy graf osiągalności oraz wyniki `Bounded: true`, `Safe: true`, `Deadlock: false`.

#pagebreak()

= Zadanie 4: Producent i konsument z ograniczonym buforem

== Opis modelu
Wykorzystano wbudowany przykład `Producer & Consumer` z menu `File -> Examples`:
- *Producent*: `P0, P1, P2` (początkowo 1 znacznik w `P0`), przejście `T0` odkłada element do bufora.
- *Konsument*: `P3, P4, P5` (początkowo 1 znacznik w `P3`), przejście `T1` pobiera element z bufora.
- *Ograniczony bufor*: `P6` (elementy w buforze, początkowo 0) oraz `P7` (wolne miejsca w buforze, początkowo 3).

#figure(image("img/zad4_siec.png", width: 70%), caption: [Model producenta i konsumenta z ograniczonym buforem — Zadanie 4])

#grid(
  columns: (1.2fr, 0.8fr),
  gutter: 10pt,
  figure(image("img/zad4_niezmienniki.png", width: 95%), caption: [Analiza niezmienników — Zadanie 4]),
  figure(image("img/zad4_state_space.png", width: 95%), caption: [State Space Analysis — Zadanie 4]),
)

== Wyniki analizy i wnioski
- *Czy sieć jest zachowawcza?* *Tak.* Wszystkie miejsca są pokryte dodatnimi P-niezmiennikami o wagach 1:
  $ M(P_0)+M(P_1)+M(P_2) = 1, quad M(P_3)+M(P_4)+M(P_5) = 1, quad M(P_6)+M(P_7) = 3. $
  Po zsumowaniu równań całkowita liczba znaczników w sieci jest stała i wynosi $1 + 1 + 3 = 5$ (każde przejście pobiera tyle samo znaczników, ile oddaje). Sieć jest też ograniczona (`Bounded: true`) oraz wolna od zakleszczeń (`Deadlock: false`), lecz nie jest bezpieczna (`Safe: false`), ponieważ w buforze mieści się do 3 znaczników.
- *Równanie określające rozmiar bufora*: *$M(P_6) + M(P_7) = 3$*. Suma zajętych (`P6`) i wolnych (`P7`) miejsc w buforze jest zawsze stała, co jednoznacznie wskazuje na rozmiar bufora równy *3*.

#pagebreak()

= Zadanie 5: Producent i konsument z nieograniczonym buforem

== Opis modelu
Sieć zmodyfikowano względem Zadania 4 poprzez usunięcie miejsca `P7` (wolnych miejsc bufora) wraz z jego łukami (`P7 -> T0` i `T1 -> P7`). Pozostałe miejsce `P6` pełni rolę bufora o nieograniczonej pojemności — producent (`T0`) może odkładać elementy niezależnie od pracy konsumenta.

#grid(
  columns: (1fr, 1fr),
  gutter: 10pt,
  figure(image("img/zad5_siec.png", width: 95%), caption: [Model z nieograniczonym buforem — Zadanie 5]),
  figure(image("img/zad5_niezmienniki.png", width: 95%), caption: [Analiza niezmienników — Zadanie 5]),
)

== Wyniki analizy i wnioski
- *Brak pełnego pokrycia miejsc*: w tabeli P-niezmienników kolumna miejsca `P6` zawiera wyłącznie zera. Równania P-niezmienników pokrywają jedynie stany producenta ($M(P_0)+M(P_1)+M(P_2)=1$) oraz konsumenta ($M(P_3)+M(P_4)+M(P_5)=1$). PIPE2 sygnalizuje to komunikatem: _„The net is not covered by positive P-Invariants, therefore we do not know if it is bounded”_.
- *Wnioski*: ze względu na brak ograniczenia w buforze `P6`, producent może wykonać dowolnie wiele cykli pracy przed uruchomieniem konsumenta, powodując nieograniczony wzrost liczby znaczników w `P6`. Sieć *nie jest zachowawcza* ani *ograniczona*.

#pagebreak()

= Zadanie 6: Przykład ilustrujący zakleszczenie

== Opis modelu
Zbudowano klasyczny przykład zakleszczenia dwóch procesów konkurujących o dwa wspólne zasoby (`P6` i `P7`) w odwrotnej kolejności:
- *Proces A* (`P0, P1, P2`): pobiera najpierw `P6` (`T0`), następnie `P7` (`T1`), po czym zwalnia oba zasoby (`T2`).
- *Proces B* (`P3, P4, P5`): pobiera najpierw `P7` (`T3`), następnie `P6` (`T4`), po czym zwalnia oba zasoby (`T5`).
- *Znakowanie początkowe*: $M_0 = (1, 0, 0, 1, 0, 0, 1, 1)$.

#figure(image("img/zad6_siec.png", width: 78%), caption: [Sieć ilustrująca zakleszczenie — Zadanie 6])

#grid(
  columns: (1.2fr, 0.8fr),
  gutter: 10pt,
  figure(image("img/zad6_graf.png", width: 95%), caption: [Graf osiągalności ze stanem zakleszczenia `S4` — Zadanie 6]),
  figure(image("img/zad6_state_space.png", width: 95%), caption: [State Space Analysis — Zadanie 6]),
)

== Wyniki analizy i wnioski
- *Graf osiągalności*: jeśli oba procesy wykonają pierwszy krok przed zwolnieniem zasobu przez drugi z nich (ścieżki `T0 -> T3` lub `T3 -> T0`), sieć przechodzi do czerwonego stanu zakleszczenia `S4` o znakowaniu $M = (0, 1, 0, 0, 1, 0, 0, 0)$. Proces A przydzielił sobie `P6` i czeka na `P7`, a Proces B przydzielił `P7` i czeka na `P6`. Ze stanu `S4` nie wychodzi żadna krawędź (`Edges To: -`) — żadne przejście nie jest aktywne.
- *State Space Analysis*: `Bounded: true`, `Safe: true`, *`Deadlock: true`* (`Shortest path to deadlock: T0 T3`).
- *Wniosek*: mimo że sieć jest ograniczona i bezpieczna, *nie jest żywa* ani *odwracalna* — po wejściu w znakowanie `S4` system ulega trwałemu zablokowaniu.
