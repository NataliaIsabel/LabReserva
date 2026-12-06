<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Entrar"/>
<%@ include file="/WEB-INF/jsp/_topo.jspf" %>
<section class="cartao login">
    <h1>Entrar</h1>
    <p class="sub">Reserve laboratórios do campus sem planilha nem mensagem perdida.</p>
    <form method="post" action="${ctx}/login" class="formulario">
        <label>E-mail
            <input type="email" name="email" required autofocus value="<c:out value='${email}'/>">
        </label>
        <label>Senha
            <input type="password" name="senha" required>
        </label>
        <label class="marcar">
            <input type="checkbox" name="lembrar" ${lembrar ? 'checked' : ''}> Lembrar meu e-mail
        </label>
        <button type="submit" class="botao">Entrar</button>
    </form>
</section>
<%@ include file="/WEB-INF/jsp/_rodape.jspf" %>
