<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Minhas reservas"/>
<%@ include file="/WEB-INF/jsp/_topo.jspf" %>
<div class="cabecalho-pagina">
    <h1>Minhas reservas</h1>
    <a class="botao" href="${ctx}/reservas/nova">Nova reserva</a>
</div>
<c:choose>
    <c:when test="${empty reservas}">
        <p class="vazio">Você ainda não tem reservas.</p>
    </c:when>
    <c:otherwise>
        <div class="rolagem">
        <table class="tabela">
            <thead><tr><th>Laboratório</th><th>Data</th><th>Horário</th><th>Part.</th><th>Finalidade</th><th>Status</th><th></th></tr></thead>
            <tbody>
            <c:forEach var="r" items="${reservas}">
                <tr>
                    <td><c:out value="${r.laboratorioCodigo}"/></td>
                    <td>${r.dataExibicao}</td>
                    <td>${r.horaInicio}–${r.horaFim}</td>
                    <td>${r.participantes}</td>
                    <td><c:out value="${r.finalidade}"/><c:if test="${not empty r.grupoRecorrencia}"> <span class="chip">semanal</span></c:if></td>
                    <td><span class="status ${r.status}">${r.status}</span></td>
                    <td>
                        <c:if test="${r.cancelavel}">
                            <form method="post" action="${ctx}/minhas-reservas" onsubmit="return confirm('Cancelar esta reserva?')">
                                <input type="hidden" name="id" value="${r.id}">
                                <button type="submit" class="botao perigo pequeno">Cancelar</button>
                            </form>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
        </div>
    </c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/jsp/_rodape.jspf" %>
