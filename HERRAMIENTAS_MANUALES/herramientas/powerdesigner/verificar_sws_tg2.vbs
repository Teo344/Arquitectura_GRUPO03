' Carga un espacio de trabajo .sws por carpetas (TG.2.x) y lista cuantos modelos hay en cada carpeta.
' uso: cscript verificar_sws_tg2.vbs <archivo.sws>
Option Explicit
Dim app, ws, i, j, c, n
Set app = CreateObject("PowerDesigner.Application")
For i = app.Models.Count - 1 To 0 Step -1
  app.Models.Item(i).Close 1
Next
On Error Resume Next
Set ws = app.ActiveWorkspace
ws.Load WScript.Arguments(0)
If Err.Number <> 0 Then
  WScript.Echo "Workspace: no se pudo cargar (" & Err.Description & ")"
  WScript.Quit 1
End If
WScript.Echo "Workspace cargado: " & ws.Name & "  carpetas=" & ws.Children.Count
For i = 0 To ws.Children.Count - 1
  Set c = ws.Children.Item(i)
  n = 0
  n = c.Children.Count
  WScript.Echo "  " & c.Name & ": " & n & " modelos"
Next
ws.Close
