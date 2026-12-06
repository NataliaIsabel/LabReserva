<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Nova reserva"/>
<%@ include file="/WEB-INF/jsp/_topo.jspf" %>
<section class="cartao">
    <h1>Nova reserva</h1>
    <p class="sub">
        <c:choose>
            <c:when test="${u.perfil == 'ALUNO'}">Até 2 h por reserva e no máximo 2 reservas futuras. O pedido fica pendente até o administrador aprovar.</c:when>
            <c:otherwise>Até ${u.perfil == 'PROFESSOR' ? '4 h' : 'o fim do expediente'} por reserva. A reserva já nasce confirmada.</c:otherwise>
        </c:choose>
    </p>
    <form method="post" action="${ctx}/reservas/nova" class="formulario duas-colunas">
        <label>Laboratório
            <select name="laboratorioId" required>
                <option value="">Selecione…</option>
                <c:forEach var="l" items="${laboratorios}">
                    <option value="${l.id}" ${l.id == param.laboratorioId ? 'selected' : ''}><c:out value="${l.codigo} - ${l.nome} (até ${l.capacidade})"/></option>
                </c:forEach>
            </select>
        </label>
        <label>Data
            <input type="date" name="data" required value="<c:out value='${param.data}'/>">
        </label>
        <label>Início
            <select name="horaInicio" required>
                <c:forEach var="h" begin="7" end="22">
                    <c:set var="hh" value="${h lt 10 ? '0' : ''}${h}:00"/>
                    <option ${hh == param.horaInicio ? 'selected' : ''}>${hh}</option>
                </c:forEach>
            </select>
        </label>
        <label>Fim
            <select name="horaFim" required>
                <c:forEach var="h" begin="8" end="23">
                    <c:set var="hh" value="${h lt 10 ? '0' : ''}${h}:00"/>
                    <option ${hh == param.horaFim ? 'selected' : ''}>${hh}</option>
                </c:forEach>
            </select>
        </label>
        <label>Participantes
            <input type="number" name="participantes" min="1" required value="<c:out value='${empty param.participantes ? 1 : param.participantes}'/>">
        </label>
        <label class="largo">Finalidade <small>(5 a 200 caracteres)</small>
            <textarea name="finalidade" rows="3" minlength="5" maxlength="200" required><c:out value="${param.finalidade}"/></textarea>
        </label>

        <c:if test="${u.podeRecorrente}">
            <fieldset class="largo recorrencia">
                <legend>Recorrência</legend>
                <label class="marcar"><input type="checkbox" name="recorrente" ${not empty param.recorrente ? 'checked' : ''}> Repetir toda semana na mesma faixa</label>
                <label>Por quantas semanas
                    <select name="semanas">
                        <c:forEach var="s" begin="2" end="8">
                            <option value="${s}" ${s == param.semanas ? 'selected' : ''}>${s} semanas</option>
                        </c:forEach>
                    </select>
                </label>
                <p class="sub">Todas as semanas são criadas juntas ou nenhuma é criada.</p>
            </fieldset>
        </c:if>

        <div class="largo acoes">
            <button type="submit" class="botao">Reservar</button>
            <a href="${ctx}/agenda" class="botao-link">Voltar para a agenda</a>
        </div>
    </form>
</section>
<%@ include file="/WEB-INF/jsp/_rodape.jspf" %>
