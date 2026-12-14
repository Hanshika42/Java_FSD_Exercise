$ErrorActionPreference = 'Stop'
$files = Get-ChildItem -Path '.\src' -Recurse -Filter '*.java' |
    ForEach-Object { '"' + $_.FullName.Replace('\', '/') + '"' }
Set-Content -Path '.\sources.txt' -Value $files -Encoding ascii
