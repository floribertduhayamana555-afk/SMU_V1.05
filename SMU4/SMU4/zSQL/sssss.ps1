#netsh advfirewall firewall show rule name=all | findstr "6010"
#netsh advfirewall firewall show rule name=all | findstr "6001"
#netsh advfirewall firewall show rule name=all | findstr "6002"
#netsh advfirewall firewall show rule name=all | findstr "6003"
#netsh advfirewall firewall show rule name=all | findstr "6004"
#netsh advfirewall firewall show rule name=all | findstr "6005"
#netsh advfirewall firewall show rule name=all | findstr "6006"
#netsh advfirewall firewall show rule name=all | findstr "6007"
#netsh advfirewall firewall show rule name=all | findstr "6008"
#netsh advfirewall firewall show rule name=all | findstr "6009"

#New-Item -ItemType Directory -Path "D:\VIRUS\SMU_V1.04-master\SMU4\SMU4\STOCKS\src\main\resources\db\migration" -Force


# pour debloquer fireware aux ports et addresses predefinies
netsh advfirewall firewall add rule name="SMU Microservices - Ports 6000-6010" dir=in action=allow protocol=TCP localport=6000-6010 remoteip=192.168.10.143
netsh advfirewall firewall add rule name="SMU Microservices - Ports 6000-6010" dir=in action=allow protocol=TCP localport=6000-6010 remoteip=192.168.10.143