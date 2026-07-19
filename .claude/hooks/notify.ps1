[console]::Beep(800, 250)
Start-Sleep -Milliseconds 80
[console]::Beep(1000, 250)
Start-Sleep -Milliseconds 80
[console]::Beep(1200, 400)

Add-Type -AssemblyName Microsoft.VisualBasic
[Microsoft.VisualBasic.Interaction]::MsgBox(
    "Claude 需要你的确认，请回到终端操作！",
    "OkOnly, Critical, SystemModal, MsgBoxSetForeground",
    "Claude Code - 需要确认"
) | Out-Null
