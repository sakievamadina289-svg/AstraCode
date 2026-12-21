# Optional per-user installation, separate from the Windows installer.
$ErrorActionPreference = 'Stop'
$homeDir = Join-Path $env:LOCALAPPDATA 'AstraCode\Navi'
New-Item -ItemType Directory -Force -Path $homeDir | Out-Null
function Save-VerifiedNaviFile($Url, $Name, $Digest) {
    $path = Join-Path $homeDir $Name
    if (Test-Path -LiteralPath $path) {
        if ((Get-FileHash -LiteralPath $path).Hash -ne $Digest) { throw "Unexpected existing file: $path" }
        return
    }
    $partial = "$path.download"
    & curl.exe --fail --location --retry 2 --output $partial $Url
    if ($LASTEXITCODE -or (Get-FileHash -LiteralPath $partial).Hash -ne $Digest) { throw "Download verification failed for $Name" }
    Move-Item -LiteralPath $partial -Destination $path
}
if (!(Test-Path -LiteralPath "$homeDir\bin\llama-completion.exe")) {
    Save-VerifiedNaviFile 'https://github.com/ggml-org/llama.cpp/releases/download/b13559/llama-b13559-bin-win-cpu-x64.zip' 'runtime.zip' '12006875947be52fd210d0b764162e86838ad7624d6e837f9978f5da8a8c8344'
    Expand-Archive -LiteralPath "$homeDir\runtime.zip" -DestinationPath "$homeDir\bin"
}
Save-VerifiedNaviFile 'https://huggingface.co/unsloth/Qwen3-4B-Instruct-2507-GGUF/resolve/main/Qwen3-4B-Instruct-2507-Q4_K_M.gguf' 'model.gguf' '3605803b982cb64aead44f6c1b2ae36e3acdb41d8e46c8a94c6533bc4c67e597'
Write-Output "Navi is ready in $homeDir"
