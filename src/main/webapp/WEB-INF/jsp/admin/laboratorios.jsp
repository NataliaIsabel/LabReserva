<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Laboratórios"/>
<%@ include file="/WEB-INF/jsp/_topo.jspf" %>
<h1>Laboratórios</h1>
<div class="lado-a-lado">
    <section class="cartao">
        <h2>${empty editandoId ? 'Novo laboratório' : 'Editar laboratório'}</h2>
        <form method="post" action="${ctx}/admin/laboratorios" class="formulario">
            <c:if test="${not empty editandoId}"><input type="hidden" name="id" value="${editandoId}"></c:if>
            <input type="hidden" name="acao" value="salvar">
            <label>Código <input name="codigo" maxlength="10" required placeholder="LAB05" value="<c:out value='${form.codigo}'/>"></label>
            <label>Nome <input name="nome" maxlength="100" required value="<c:out value='${form.nome}'/>"></label>
            <label>Capacidade <input type="number" name="capacidade" min="1" max="500" required value="<c:out value='${form.capacidade}'/>"></label>
            <label>Recursos <textarea name="recursos" rows="2" maxlength="255"><c:out value="${form.recursos}"/></textarea></label>
            <label class="marcar"><input type="checkbox" name="ativo" ${form.ativo eq null or form.ativo ? 'checked' : ''}> Ativo (recebe reservas)</label>
            <div class="acoes">
                <button class="botao" type="submit">Salvar</button>
                <c:if test="${not empty editandoId}"><a class="botao-link" href="${ctx}/admin/laboratorios">Cancelar edição</a></c:if>
            </div>
        </form>
    </section>
    <div class="rolagem">
    <table class="tabela">
        <thead><tr><th>Código</th><th>Nome</th><th>Cap.</th><th>Situação</th><th></th></tr></thead>
        <tbody>
        <c:forEach var="l" items="${laboratorios}">
            <tr class="${l.ativo ? '' : 'inativo'}">
                <td><c:out value="${l.codigo}"/></td>
                <td><c:out value="${l.nome}"/><br><small><c:out value="${l.recursos}"/></small></td>
                <td>${l.capacidade}</td>
                <td>${l.ativo ? 'Ativo' : 'Inativo'}</td>
                <td class="acoes-linha">
                    <a class="botao-link" href="${ctx}/admin/laboratorios?editar=${l.id}">Editar</a>
                    <form method="post" action="${ctx}/admin/laboratorios">
                        <input type="hidden" name="id" value="${l.id}">
                        <button name="acao" value="${l.ativo ? 'desativar' : 'ativar'}" class="botao pequeno ${l.ativo ? 'perigo' : ''}">${l.ativo ? 'Desativar' : 'Ativar'}</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
    </div>
</div>
<%@ include file="/WEB-INF/jsp/_rodape.jspf" %>
