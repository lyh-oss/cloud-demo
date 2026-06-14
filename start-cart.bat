@echo off
cd services/service-cart
mvn spring-boot:run > cart-start.log 2>&1
pause