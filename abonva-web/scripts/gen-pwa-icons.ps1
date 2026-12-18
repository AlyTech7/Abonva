Add-Type -AssemblyName System.Drawing
$outDir = Join-Path $PSScriptRoot "..\public"
function New-AbonvaIcon([int]$size, [string]$path) {
  $bmp = New-Object System.Drawing.Bitmap $size, $size
  $g = [System.Drawing.Graphics]::FromImage($bmp)
  $g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
  $g.Clear([System.Drawing.Color]::FromArgb(255, 11, 15, 20))
  $sw = [Math]::Max(2, [int]($size * 5 / 64))
  $pen = New-Object System.Drawing.Pen ([System.Drawing.Color]::FromArgb(255, 182, 255, 59)), $sw
  $pen.StartCap = [System.Drawing.Drawing2D.LineCap]::Round
  $pen.EndCap = [System.Drawing.Drawing2D.LineCap]::Round
  $pen.LineJoin = [System.Drawing.Drawing2D.LineJoin]::Round
  $x1 = $size * 12 / 64; $y1 = $size * 44 / 64
  $x2 = $size * 32 / 64; $y2 = $size * 12 / 64
  $x3 = $size * 52 / 64; $y3 = $size * 44 / 64
  $g.DrawLine($pen, $x1, $y1, $x2, $y2)
  $g.DrawLine($pen, $x2, $y2, $x3, $y3)
  $r = $size * 4 / 64
  $g.FillEllipse(
    (New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(255, 90, 209, 255))),
    ($size * 32 / 64 - $r),
    ($size * 44 / 64 - $r),
    ($r * 2),
    ($r * 2)
  )
  $bmp.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
  $g.Dispose()
  $bmp.Dispose()
}
New-AbonvaIcon 192 (Join-Path $outDir "icon-192.png")
New-AbonvaIcon 512 (Join-Path $outDir "icon-512.png")
Write-Host "Wrote icon-192.png and icon-512.png to $outDir"