function r(t){return t?t.startsWith("data:")?t:t.startsWith("http://localhost:9001/")?t.replace("http://localhost:9001/","http://192.168.252.132:9001/"):t:""}export{r};
