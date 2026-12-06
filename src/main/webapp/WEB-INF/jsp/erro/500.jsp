<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Erro interno"/>
<%@ include file="/WEB-INF/jsp/_topo.jspf" %>
<section class="cartao erro-pagina">
    <p class="codigo-erro">500</p>
    <h1>Erro interno</h1>
    <p>Algo deu errado do nosso lado. Tente novamente em instantes.</p>
    <a class="botao" href="${ctx}/agenda">Ir para a agenda</a>
</section>
<%@ include file="/WEB-INF/jsp/_rodape.jspf" %>
