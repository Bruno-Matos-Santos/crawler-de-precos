@echo off
echo ===================================================
echo   Compilando e Executando o Crawler de Precos
echo ===================================================
echo.

:: Verifica se o Java esta no PATH
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERRO] O comando 'java' nao foi encontrado no seu PATH.
    echo Por favor, certifique-se de que o JRE ou JDK esta instalado e configurado nas variaveis de ambiente.
    pause
    exit /b 1
)

:: Verifica se o javac esta no PATH
javac -version >nul 2>&1
if %errorlevel% neq 0 (
    echo [AVISO] O comando 'javac' nao foi encontrado no seu PATH.
    echo Se voce estiver usando uma IDE (como IntelliJ, Eclipse ou VS Code), 
    echo ela gerenciara a compilacao e execucao automaticamente usando o pom.xml.
    echo.
    echo Para compilar via terminal, voce precisa instalar o JDK e adicionar a pasta 'bin' do JDK ao PATH.
    pause
    exit /b 1
)

:: Cria o diretorio bin se nao existir
if not exist bin (
    mkdir bin
)

echo Compilando as classes do projeto...
javac -cp "lib/*;bin" -d bin src/com/crawler/model/LinkProduto.java src/com/crawler/model/Produto.java src/com/crawler/model/HistoricoPreco.java src/com/crawler/util/HtmlFetcher.java src/com/crawler/util/LocalDateTypeAdapter.java src/com/crawler/util/JsonExporter.java src/com/crawler/parser/AmazonParser.java src/com/crawler/parser/KabumParser.java src/com/crawler/parser/ParserManager.java src/com/crawler/service/PriceCrawlerService.java src/com/crawler/Main.java

if %errorlevel% neq 0 (
    echo.
    echo [ERRO] Falha na compilacao do projeto.
    pause
    exit /b %errorlevel%
)

echo Compilacao concluida com sucesso!
echo.
echo Executando a classe principal (Main)...
echo.
java -cp "lib/*;bin" com.crawler.Main

echo.
pause
