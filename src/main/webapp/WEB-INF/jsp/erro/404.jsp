<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Página não encontrada"/>
<%@ include file="/WEB-INF/jsp/_topo.jspf" %>
<section class="cartao erro-pagina">
    <p class="codigo-erro">404</p>
    <h1>Página não encontrada</h1>
    <p>O endereço acessado não existe ou o registro foi removido.</p>
    <a class="botao" href="${ctx}/agenda">Ir para a agenda</a>
</section>
<%@ include file="/WEB-INF/jsp/_rodape.jspf" %>
