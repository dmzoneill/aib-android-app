.PHONY: setup test-setup test

JARS := build/test-jars
CP := $(JARS)/junit.jar:$(JARS)/hamcrest.jar:$(JARS)/httpclient.jar:$(JARS)/httpcore.jar:$(JARS)/commons-logging.jar:$(JARS)/commons-codec.jar
SRC := src/ie/aib/onTimedOut.java src/ie/aib/Timeout.java \
	src/ie/aib/entities/StandingOrder.java src/ie/aib/entities/Account.java \
	src/ie/aib/entities/Payee.java src/ie/aib/web/EasyX509TrustManager.java \
	src/ie/aib/web/EasySSLSocketFactory.java src/ie/aib/web/WebHelper.java

setup:
	@true

test-setup:
	mkdir -p $(JARS) build/classes
	curl -fsSL -o $(JARS)/junit.jar \
		https://repo1.maven.org/maven2/junit/junit/4.13.2/junit-4.13.2.jar
	curl -fsSL -o $(JARS)/hamcrest.jar \
		https://repo1.maven.org/maven2/org/hamcrest/hamcrest-core/1.3/hamcrest-core-1.3.jar
	curl -fsSL -o $(JARS)/httpclient.jar \
		https://repo1.maven.org/maven2/org/apache/httpcomponents/httpclient/4.5.14/httpclient-4.5.14.jar
	curl -fsSL -o $(JARS)/httpcore.jar \
		https://repo1.maven.org/maven2/org/apache/httpcomponents/httpcore/4.4.16/httpcore-4.4.16.jar
	curl -fsSL -o $(JARS)/commons-logging.jar \
		https://repo1.maven.org/maven2/commons-logging/commons-logging/1.2/commons-logging-1.2.jar
	curl -fsSL -o $(JARS)/commons-codec.jar \
		https://repo1.maven.org/maven2/commons-codec/commons-codec/1.11/commons-codec-1.11.jar

test: test-setup
	javac -encoding UTF-8 -cp "$(CP)" -sourcepath "src/test/stubs:src" \
		-d build/classes $(SRC)
	javac -encoding UTF-8 -cp "build/classes:$(CP)" \
		-sourcepath "src/test/java:src/test/stubs:src" -d build/classes \
		src/test/java/ie/aib/web/WebHelperHtmlTest.java
	java -cp "build/classes:$(CP)" org.junit.runner.JUnitCore ie.aib.web.WebHelperHtmlTest
