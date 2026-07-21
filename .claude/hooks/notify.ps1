# === 声音1：需要审批/确认 ===
# 低-高交替音（疑问/提醒感）
[console]::Beep(440, 180)
Start-Sleep -Milliseconds 100
[console]::Beep(660, 180)
Start-Sleep -Milliseconds 100
[console]::Beep(440, 180)
Start-Sleep -Milliseconds 100
[console]::Beep(660, 350)

Add-Type -AssemblyName Microsoft.VisualBasic
[Microsoft.VisualBasic.Interaction]::MsgBox(
    "Claude 需要你的确认，请回到终端操作！",
    "OkOnly, Critical, SystemModal, MsgBoxSetForeground",
    "Claude Code - 需要确认"
) | Out-Null
