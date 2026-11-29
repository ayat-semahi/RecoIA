@echo off
start "discovery-server" cmd /k "cd /d C:\Users\MPS\RecoIA\discovery-server && mvnw spring-boot:run"
timeout /t 40 /nobreak
start "user-service" cmd /k "cd /d C:\Users\MPS\RecoIA\user-service && mvnw spring-boot:run"
start "catalog-service" cmd /k "cd /d C:\Users\MPS\RecoIA\catalog-service && mvnw spring-boot:run"
start "interaction-service" cmd /k "cd /d C:\Users\MPS\RecoIA\interaction-service && mvnw spring-boot:run"
start "reco-service" cmd /k "cd /d C:\Users\MPS\RecoIA\reco-service && mvnw spring-boot:run"