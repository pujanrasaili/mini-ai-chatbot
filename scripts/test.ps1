$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot

$output = Join-Path ([System.IO.Path]::GetTempPath()) (
    "nexusai-tests-" + [guid]::NewGuid().ToString()
)

New-Item -ItemType Directory -Path $output | Out-Null

try {
    $sources = @(
        Get-ChildItem -Path @(
            (Join-Path $root "src"),
            (Join-Path $root "tests")
        ) -Recurse -File -Filter "*.java" |
            Select-Object -ExpandProperty FullName
    )

    javac --release 17 -encoding UTF-8 -Xlint:all -Werror `
        -d "$output" @sources

    if ($LASTEXITCODE -ne 0) {
        throw "Compilation failed."
    }

    java "-Djava.awt.headless=true" -cp "$output" ChatBotTest

    if ($LASTEXITCODE -ne 0) {
        throw "Regression tests failed."
    }
}
finally {
    Remove-Item -LiteralPath $output -Recurse -Force
}
