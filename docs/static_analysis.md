# Analisi Statica e Standard di Codifica

In questo progetto sono stati integrati strumenti per il controllo della qualità del codice e la sincronizzazione dello stile di formattazione tra i vari membri del team.

## EditorConfig
Il file `.editorconfig` nella root del progetto serve a uniformare automaticamente le impostazioni di Android Studio (e di altri IDE compatibili).
Le regole principali includono:
- Indentazione fissa a 4 spazi.
- Lunghezza massima della riga impostata a 100 caratteri.
- Codifica dei file in UTF-8.
- Rimozione automatica degli spazi bianchi a fine riga.

## Strumenti di Analisi Statica
La configurazione Gradle include ora tre tool principali per l'analisi del codice:

### 1. Checkstyle
Utilizzato per verificare l'aderenza agli standard di formattazione e convenzioni di naming Java.
- **Configurazione**: `config/checkstyle/checkstyle.xml`
- **Controlli inclusi**: Naming delle variabili, gestione degli import, posizionamento delle parentesi, ecc.

### 2. PMD
Analizza il codice sorgente per individuare potenziali bug e "code smells".
- **Configurazione**: `config/pmd/ruleset.xml`
- **Controlli inclusi**: Blocchi catch vuoti, variabili inutilizzate, complessità ciclotomatica.

### 3. Android Lint
Strumento nativo di Android per l'analisi di performance, sicurezza e problemi legati alle API di sistema.
- **Configurazione**: Integrata nel blocco `lint {}` di `app/build.gradle.kts`.

## Pipeline GitLab CI
È stato aggiunto uno stage dedicato chiamato `static_analysis` che viene eseguito prima della fase di test.
- I report dettagliati (in formato HTML e XML) vengono salvati come artefatti della pipeline e sono consultabili per una settimana nella sezione "Build > Artifacts" di GitLab.

## Utilizzo Locale
È possibile eseguire tutti i controlli localmente tramite il comando:
```bash
./gradlew lint checkstyle pmd
```
I report verranno generati nella cartella `app/build/reports/`.

---
*Nota: Attualmente Checkstyle e PMD sono configurati con `ignoreFailures = true` per permettere la consultazione dei report senza bloccare la pipeline durante la fase di pulizia iniziale del codice esistente.*
