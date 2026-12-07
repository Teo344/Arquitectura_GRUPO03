# Actualiza el índice de contenidos y los índices de tablas e ilustraciones (TablesOfFigures)
# de los .docx indicados y, si se pide, exporta el PDF a otra carpeta.
# Uso: pwsh -File indices_tg2.ps1 -Docx a.docx,b.docx [-PdfEn C:\carpeta]
param([Parameter(Mandatory = $true)][string[]]$Docx, [string]$PdfEn)
$word = New-Object -ComObject Word.Application
$word.Visible = $false
try {
    foreach ($d in $Docx) {
        $d = (Resolve-Path $d).Path
        $doc = $word.Documents.Open($d)
        foreach ($i in 1..2) {
            foreach ($t in $doc.TablesOfContents) { $t.Update() }
            foreach ($t in $doc.TablesOfFigures) { $t.Update() }
        }
        "{0}: {1} paginas" -f [IO.Path]::GetFileName($d), $doc.ComputeStatistics(2)
        $doc.Save()
        if ($PdfEn) { $doc.ExportAsFixedFormat((Join-Path $PdfEn ([IO.Path]::GetFileNameWithoutExtension($d) + '.pdf')), 17) }
        $doc.Close()
    }
} finally { $word.Quit() }
