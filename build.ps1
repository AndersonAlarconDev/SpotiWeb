$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
Add-Type -AssemblyName System.Drawing
$icon = [IO.BinaryWriter]::new([IO.File]::Create("$PSScriptRoot\SpotiWeb.ico"))
try {
    $sizes = @(16, 24, 32, 48, 64, 128, 256)
    $icon.Write([uint16]0)
    $icon.Write([uint16]1)
    $icon.Write([uint16]$sizes.Count)
    $offset = 6 + 16 * $sizes.Count
    $images = @()
    foreach ($size in $sizes) {
        $bitmap = [Drawing.Bitmap]::new($size,$size)
        $g = [Drawing.Graphics]::FromImage($bitmap)
        $g.SmoothingMode = 'AntiAlias'
        $g.ScaleTransform($size/128, $size/128)
        $brush = [Drawing.Drawing2D.LinearGradientBrush]::new([Drawing.Point]::new(0,0),[Drawing.Point]::new(128,128),[Drawing.Color]::FromArgb(100,255,192),[Drawing.Color]::FromArgb(12,192,102))
        $g.FillEllipse($brush,2,2,124,124)
        $pen = [Drawing.Pen]::new([Drawing.Color]::FromArgb(12,24,23),11)
        $pen.StartCap = $pen.EndCap = 'Round'
        $heights = @(10,23,34,16,25)
        for ($i=0; $i -lt 5; $i++) {
            $x = 30 + 17*$i
            $g.DrawLine($pen,$x,(64-$heights[$i]),$x,(64+$heights[$i]))
        }
        $stream = [IO.MemoryStream]::new()
        $bitmap.Save($stream,[Drawing.Imaging.ImageFormat]::Png)
        $images += ,$stream.ToArray()
        $icon.Write([byte]($size%256))
        $icon.Write([byte]($size%256))
        $icon.Write([uint16]0)
        $icon.Write([uint16]1)
        $icon.Write([uint16]32)
        $icon.Write([uint32]$stream.Length)
        $icon.Write([uint32]$offset)
        $offset += $stream.Length
        $stream.Dispose()
        $pen.Dispose()
        $brush.Dispose()
        $g.Dispose()
        $bitmap.Dispose()
    }
    foreach ($data in $images) { $icon.Write($data) }
} finally { $icon.Dispose() }
$compiler = "$env:WINDIR\Microsoft.NET\Framework64\v4.0.30319\csc.exe"
if (!(Test-Path $compiler)) { $compiler = "$env:WINDIR\Microsoft.NET\Framework\v4.0.30319\csc.exe" }
& $compiler /nologo /target:winexe /platform:anycpu /win32icon:SpotiWeb.ico /out:SpotiWeb.exe SpotiWeb.cs
if ($LASTEXITCODE) { throw 'Error de compilacion' }
