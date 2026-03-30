$pid = (Get-NetTCPConnection -LocalPort 8080 -ErrorAction SilentlyContinue).OwningProcess
if ($pid) {
  Get-Process -Id $pid | Select-Object Id, ProcessName
  Stop-Process -Id $pid -Force
}
& .\mvnw.cmd spring-boot:run
