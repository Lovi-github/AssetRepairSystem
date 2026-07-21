# === 声音3：主Agent（整个对话）完成 ===
# 四连升调（庄重结束感，与子Agent区分）
[console]::Beep(523, 280)
Start-Sleep -Milliseconds 180
[console]::Beep(784, 280)
Start-Sleep -Milliseconds 180
[console]::Beep(1047, 280)
Start-Sleep -Milliseconds 180
[console]::Beep(1568, 420)

Add-Type -AssemblyName Microsoft.VisualBasic
[Microsoft.VisualBasic.Interaction]::MsgBox(
    "Claude 已完成任务，请查看结果。",
    "OkOnly, Information, SystemModal, MsgBoxSetForeground",
    "Claude Code - 任务完成"
) | Out-Null
