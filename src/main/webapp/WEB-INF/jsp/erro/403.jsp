<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Acesso negado"/>
<%@ include file="/WEB-INF/jsp/_topo.jspf" %>
<section class="cartao erro-pagina">
    <p class="codigo-erro">403</p>
    <h1>Acesso negado</h1>
    <p>Esta área é restrita ao administrador.</p>
    <a class="botao" href="${ctx}/agenda">Ir para a agenda</a>
</section>
<%@ include file="/WEB-INF/jsp/_rodape.jspf" %>
