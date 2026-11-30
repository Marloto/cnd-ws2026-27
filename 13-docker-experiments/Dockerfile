# Basis Image
FROM alpine

# Wird als Umgebungsvariable definiert, gilt im Bauprozess, aber auch im Container
# -> kann beim erzeugen des Containers neu belegt werden, z.B. docker run -e PLACE=Stuff irgendwas
ENV PLACE=World

# Ist eine Umgebungsvariable nur für den Bauprozess, kann im docker build überschrieben werden
ARG BUILD_STUFF=123

# Wechselt in den Ordner, legt es an und führt alles nachfolgende in diesem Ordner aus
# Gilt auch für den gestarteten Container, der in diesem Ordner beginnt
# Kann ebenfalls beim docker run überschrieben werden
WORKDIR /stuff

# Shell Befehle, jeder RUN erzeugt eine Schicht, Daten bleiben je Schicht erhalten
RUN echo "Hello $BUILD_STUFF" > bar

RUN echo "Hello Universe" > test

# Kopiert Dateien vom Host ins Image, bei . alles was an dem Ort liegt
# oder ... mittels .dockerignore
COPY other .

# RUN rm bar

# Bezieht sich auf Ports
EXPOSE 80

# Wird hinterlegt, wird ausgeführt wenn aus dem Image ein Container entsteht
# und nichts angegeben wird, z.B. docker run irgendwas
# Kann überschrieben werden mit docker run irgendwas <some-cmd>, z.B. docker run irgendwas ash zum starten der Shell
CMD ["bar"]

# Was unterscheidet CMD und ENTRYPOINT?
ENTRYPOINT ["cat"]

# Docker startet den initialen Prozess im Container immer als Kombination
# aus ENTRYPOINT und CMD -> beides wird "Concatiniert" also ENTRYPOINT + CMD
# Beispiel bei CMD ["cat","bar"] und ENTRYPOINT ["cat","bar"] entsteht
# ein Startbefehl "cat bar cat bar"
# Beispiel bei CMD ["bar"] und ENTRYPOINT ["cat"] entsteht
# ein Startbefehl "cat bar"
# -> docker run befehle überschreiben den CMD-Teil, nicht den ENTRYPOINT

# Bauen über "docker build", neuere Variante ist "docker buildx"