package com.gempukku.swccgo.game.state;

import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.timing.BattleSideStats;
import com.gempukku.swccgo.logic.timing.GameStats;
import com.gempukku.swccgo.logic.timing.GuiUtils;
import com.gempukku.swccgo.logic.timing.PodraceStats;
import com.gempukku.swccgo.logic.timing.SeatStats;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class EventSerializer {
    public Node serializeEvent(Document doc, GameEvent gameEvent) {
        Element eventElem = doc.createElement("ge");
        eventElem.setAttribute("type", gameEvent.getType().name());
        if (gameEvent.getAchievementId() != null)
            eventElem.setAttribute("achievementId", gameEvent.getAchievementId());
        if (gameEvent.getAchievementName() != null)
            eventElem.setAttribute("achievementName", gameEvent.getAchievementName());
        if (gameEvent.getAchievementDescription() != null)
            eventElem.setAttribute("achievementDescription", gameEvent.getAchievementDescription());
        if (gameEvent.getPoints() != null)
            eventElem.setAttribute("points", gameEvent.getPoints().toString());
        if (gameEvent.getMetal() != null)
            eventElem.setAttribute("metal", gameEvent.getMetal());
        if (gameEvent.getBlueprintId() != null)
            eventElem.setAttribute("blueprintId", gameEvent.getBlueprintId());
        if (gameEvent.getTestingText() != null)
            eventElem.setAttribute("testingText", gameEvent.getTestingText());
        if (gameEvent.getBackSideTestingText() != null)
            eventElem.setAttribute("backSideTestingText", gameEvent.getBackSideTestingText());
        if (gameEvent.getHorizontal() != null)
            eventElem.setAttribute("horizontal", gameEvent.getHorizontal().toString());
        if (gameEvent.getCardId() != null)
            eventElem.setAttribute("cardId", gameEvent.getCardId().toString());
        if (gameEvent.getIndex() != null)
            eventElem.setAttribute("index", gameEvent.getIndex().toString());
        if (gameEvent.getZoneOwnerId() != null)
            eventElem.setAttribute("zoneOwnerId", gameEvent.getZoneOwnerId());
        if (gameEvent.getSystemName() != null)
            eventElem.setAttribute("systemName", gameEvent.getSystemName());
        if (gameEvent.getLocationIndex() != null)
            eventElem.setAttribute("locationIndex", gameEvent.getLocationIndex().toString());
        if (gameEvent.getLocationIndexes() != null) {
            StringBuilder sb = new StringBuilder();
            boolean first = true;
            for (Integer locationIndex : gameEvent.getLocationIndexes()) {
                if (!first) sb.append(",");
                sb.append(locationIndex);
                first = false;
            }
            eventElem.setAttribute("locationIndexes", sb.toString());
        }
        if (gameEvent.getParticipantId() != null)
            eventElem.setAttribute("participantId", gameEvent.getParticipantId());
        if (gameEvent.getAllParticipantIds() != null) {
            StringBuilder sb = new StringBuilder();
            boolean first = true;
            for (String participantId : gameEvent.getAllParticipantIds()) {
                if (!first) sb.append(",");
                sb.append(participantId);
                first = false;
            }
            eventElem.setAttribute("allParticipantIds", sb.toString());
        }
        if (gameEvent.getSeatPlan() != null) {
            List<String> teams = new ArrayList<>(), sides = new ArrayList<>();
            for (SeatPlan.Seat seat : gameEvent.getSeatPlan().getSeats()) {
                teams.add(String.valueOf(seat.getTeam()));
                sides.add(seat.getDeckSide().name());
            }
            eventElem.setAttribute("teams", String.join(",", teams));
            eventElem.setAttribute("sides", String.join(",", sides));
        }
        if (gameEvent.getLooks() != null && gameEvent.getAllParticipantIds() != null) {
            List<String> titles = new ArrayList<>(), backs = new ArrayList<>(), mats = new ArrayList<>(), shelves = new ArrayList<>(), scenes = new ArrayList<>();
            for (String participantId : gameEvent.getAllParticipantIds()) {
                SeatLook look = gameEvent.getLooks().get(participantId);
                titles.add(look == null ? "" : look.title());
                backs.add(look == null ? "" : look.back());
                mats.add(look == null ? "" : look.mat());
                shelves.add(look == null ? "" : look.shelf());
                scenes.add(look == null ? "" : look.scene());
            }
            eventElem.setAttribute("titles", String.join(",", titles));
            eventElem.setAttribute("backs", String.join(",", backs));
            eventElem.setAttribute("mats", String.join(",", mats));
            eventElem.setAttribute("shelves", String.join(",", shelves));
            eventElem.setAttribute("scenes", String.join(",", scenes));
        }
        if (gameEvent.getTableRules() != null)
            eventElem.setAttribute("tableRules", gameEvent.getTableRules().entrySet().stream()
                    .map(rule -> rule.getKey() + ":" + rule.getValue()).collect(java.util.stream.Collectors.joining(",")));
        if (gameEvent.getPhase() != null)
            eventElem.setAttribute("phase", gameEvent.getPhase());
        if (gameEvent.getTargetCardId() != null)
            eventElem.setAttribute("targetCardId", gameEvent.getTargetCardId().toString());
        if (gameEvent.getZone() != null)
            eventElem.setAttribute("zone", gameEvent.getZone().name());
        if (gameEvent.isInverted() != null)
            eventElem.setAttribute("inverted", gameEvent.isInverted().toString());
        if (gameEvent.isSideways() != null)
            eventElem.setAttribute("sideways", gameEvent.isSideways().toString());
        if (gameEvent.isFrozen() != null)
            eventElem.setAttribute("frozen", gameEvent.isFrozen().toString());
        if (gameEvent.isSuspendedOrTurnedOff() != null)
            eventElem.setAttribute("suspended", gameEvent.isSuspendedOrTurnedOff().toString());
        if (gameEvent.isCollapsed() != null)
            eventElem.setAttribute("collapsed", gameEvent.isCollapsed().toString());
        if (gameEvent.getCount() != null)
            eventElem.setAttribute("count", gameEvent.getCount().toString());
        if (gameEvent.getPassing() != null)
            gameEvent.getPassing().forEach(eventElem::setAttribute);
        if (gameEvent.getSeconds() != null)
            eventElem.setAttribute("seconds", gameEvent.getSeconds().stream().map(String::valueOf).collect(java.util.stream.Collectors.joining(",")));
        if (gameEvent.getCardInfo() != null)
            eventElem.setAttribute("info", gameEvent.getCardInfo());
        if (gameEvent.getDestinyText() != null)
            eventElem.setAttribute("destinyText", gameEvent.getDestinyText());
        if (gameEvent.getPlayerAttacking() != null)
            eventElem.setAttribute("playerAttacking", gameEvent.getPlayerAttacking());
        if (gameEvent.getPlayerDefending() != null)
            eventElem.setAttribute("playerDefending", gameEvent.getPlayerDefending());
        if (gameEvent.getOtherCardIds() != null) {
            StringBuilder sb = new StringBuilder();
            boolean first = true;
            for (int cardId : gameEvent.getOtherCardIds()) {
                if (!first) sb.append(",");
                sb.append(cardId);
                first = false;
            }
            eventElem.setAttribute("otherCardIds", sb.toString());
        }
        if (gameEvent.getOtherCardIds2() != null) {
            StringBuilder sb = new StringBuilder();
            boolean first = true;
            for (int cardId : gameEvent.getOtherCardIds2()) {
                if (!first) sb.append(",");
                sb.append(cardId);
                first = false;
            }
            eventElem.setAttribute("otherCardIds2", sb.toString());
        }
        if (gameEvent.getMessage() != null)
            eventElem.setAttribute("message", gameEvent.getMessage());
        if (gameEvent.getGameStats() != null) {
            GameStats gameStats = gameEvent.getGameStats();

            eventElem.setAttribute("darkForceGeneration", GuiUtils.formatAsString(gameStats.getDarkForceGeneration(), true));
            eventElem.setAttribute("lightForceGeneration", GuiUtils.formatAsString(gameStats.getLightForceGeneration(), true));
            eventElem.setAttribute("darkBattlePower", GuiUtils.formatAsString(gameStats.getDarkBattlePower(), true));
            eventElem.setAttribute("lightBattlePower", GuiUtils.formatAsString(gameStats.getLightBattlePower(), true));
            eventElem.setAttribute("darkBattleNumDestinyToPower", String.valueOf(gameStats.getDarkBattleNumDestinyToPower()));
            eventElem.setAttribute("lightBattleNumDestinyToPower", String.valueOf(gameStats.getLightBattleNumDestinyToPower()));
            eventElem.setAttribute("darkBattleNumBattleDestiny", String.valueOf(gameStats.getDarkBattleNumBattleDestiny()));
            eventElem.setAttribute("lightBattleNumBattleDestiny", String.valueOf(gameStats.getLightBattleNumBattleDestiny()));
            eventElem.setAttribute("darkBattleNumDestinyToAttrition", String.valueOf(gameStats.getDarkBattleNumDestinyToAttrition()));
            eventElem.setAttribute("lightBattleNumDestinyToAttrition", String.valueOf(gameStats.getLightBattleNumDestinyToAttrition()));
            eventElem.setAttribute("darkBattleDamageRemaining", GuiUtils.formatAsString(gameStats.getDarkBattleDamageRemaining(), true));
            eventElem.setAttribute("lightBattleDamageRemaining", GuiUtils.formatAsString(gameStats.getLightBattleDamageRemaining(), true));
            eventElem.setAttribute("darkBattleAttritionRemaining", GuiUtils.formatAsString(gameStats.getDarkBattleAttritionRemaining(), true));
            eventElem.setAttribute("lightBattleAttritionRemaining", GuiUtils.formatAsString(gameStats.getLightBattleAttritionRemaining(), true));
            eventElem.setAttribute("darkImmuneToRemainingAttrition", String.valueOf(gameStats.isDarkImmuneToRemainingAttrition()));
            eventElem.setAttribute("lightImmuneToRemainingAttrition", String.valueOf(gameStats.isLightImmuneToRemainingAttrition()));
            eventElem.setAttribute("darkSabaccTotal", GuiUtils.formatAsString(gameStats.getDarkSabaccTotal(), true));
            eventElem.setAttribute("lightSabaccTotal", GuiUtils.formatAsString(gameStats.getLightSabaccTotal(), true));
            eventElem.setAttribute("darkDuelOrLightsaberCombatTotal", GuiUtils.formatAsString(gameStats.getDarkDuelOrLightsaberCombatTotal(), true));
            eventElem.setAttribute("lightDuelOrLightsaberCombatTotal", GuiUtils.formatAsString(gameStats.getLightDuelOrLightsaberCombatTotal(), true));
            eventElem.setAttribute("darkDuelOrLightsaberCombatNumDestiny", String.valueOf(gameStats.getDarkDuelOrLightsaberCombatNumDestiny()));
            eventElem.setAttribute("lightDuelOrLightsaberCombatNumDestiny", String.valueOf(gameStats.getLightDuelOrLightsaberCombatNumDestiny()));
            eventElem.setAttribute("attackingPowerOrFerocityInAttack", GuiUtils.formatAsString(gameStats.getAttackingPowerOrFerocityInAttack(), true));
            eventElem.setAttribute("defendingPowerOrFerocityInAttack", GuiUtils.formatAsString(gameStats.getDefendingPowerOrFerocityInAttack(), true));
            eventElem.setAttribute("attackingNumDestinyInAttack", String.valueOf(gameStats.getAttackingNumDestinyInAttack()));
            eventElem.setAttribute("defendingNumDestinyInAttack", String.valueOf(gameStats.getDefendingNumDestinyInAttack()));
            eventElem.setAttribute("darkRaceTotal", GuiUtils.formatAsString(gameStats.getDarkRaceTotal(), true));
            eventElem.setAttribute("lightRaceTotal", GuiUtils.formatAsString(gameStats.getLightRaceTotal(), true));
            eventElem.setAttribute("darkPoliticsTotal", GuiUtils.formatAsString(gameStats.getDarkPoliticsTotal(), true));
            eventElem.setAttribute("lightPoliticsTotal", GuiUtils.formatAsString(gameStats.getLightPoliticsTotal(), true));


            // Read by the new table only: "12:Hit,Disarmed 34:Missing"
            List<String> cardStates = new ArrayList<>();
            for (Map.Entry<Integer, String> cardState : gameStats.getCardStates().entrySet())
                cardStates.add(cardState.getKey() + ":" + cardState.getValue());
            eventElem.setAttribute("cardStates", String.join(" ", cardStates));

            for (Map.Entry<String, Map<Zone, Integer>> playerZoneSizes : gameStats.getZoneSizes().entrySet()) {
                final Element playerZonesElem = doc.createElement("playerZones");
                playerZonesElem.setAttribute("name", playerZoneSizes.getKey());

                for (Map.Entry<Zone, Integer> zoneSizes : playerZoneSizes.getValue().entrySet()) {
                    playerZonesElem.setAttribute(zoneSizes.getKey().name(), zoneSizes.getValue().toString());
                }
                SeatStats seat = gameStats.getSeats().get(playerZoneSizes.getKey());
                if (seat != null)
                    setSeatAttributes(playerZonesElem, seat);
                eventElem.appendChild(playerZonesElem);
            }

            final Element darkPowerAtLocationsElem = doc.createElement("darkPowerAtLocations");
            for (Map.Entry<Integer, Float> darkPowerAtLocations : gameStats.getDarkPowerAtLocations().entrySet()) {
                darkPowerAtLocationsElem.setAttribute("locationIndex" + darkPowerAtLocations.getKey(), GuiUtils.formatAsString(darkPowerAtLocations.getValue(), true));
            }
            eventElem.appendChild(darkPowerAtLocationsElem);

            final Element lightPowerAtLocationsElem = doc.createElement("lightPowerAtLocations");
            for (Map.Entry<Integer, Float> lightPowerAtLocations : gameStats.getLightPowerAtLocations().entrySet()) {
                lightPowerAtLocationsElem.setAttribute("locationIndex" + lightPowerAtLocations.getKey(), GuiUtils.formatAsString(lightPowerAtLocations.getValue(), true));
            }
            eventElem.appendChild(lightPowerAtLocationsElem);

            for (Map.Entry<String, SeatStats> seat : gameStats.getSeats().entrySet()) {
                final Element powerAtLocationsElem = doc.createElement("powerAtLocations");
                powerAtLocationsElem.setAttribute("name", seat.getKey());
                for (Map.Entry<Integer, Float> power : seat.getValue().powerAtLocations().entrySet())
                    powerAtLocationsElem.setAttribute("locationIndex" + power.getKey(), number(power.getValue()));
                eventElem.appendChild(powerAtLocationsElem);
            }

            PodraceStats podrace = gameStats.getPodrace();
            if (podrace != null) {
                final Element podraceElem = doc.createElement("podrace");
                podraceElem.setAttribute("racers", String.join(",", podrace.racers()));
                if (podrace.controlOf() != null)
                    podraceElem.setAttribute("controlOf", podrace.controlOf());
                if (podrace.winner() != null)
                    podraceElem.setAttribute("winner", podrace.winner());
                if (!podrace.losers().isEmpty())
                    podraceElem.setAttribute("losers", String.join(",", podrace.losers()));
                eventElem.appendChild(podraceElem);
            }

            for (BattleSideStats side : gameStats.getBattleSides()) {
                final Element sideElem = doc.createElement("battleSide");
                sideElem.setAttribute("side", side.attackers() ? "attackers" : "defenders");
                sideElem.setAttribute("players", String.join(",", side.players()));
                sideElem.setAttribute("joined", String.join(",", side.joined()));
                sideElem.setAttribute("power", number(side.power()));
                sideElem.setAttribute("numBattleDestiny", String.valueOf(side.numBattleDestiny()));
                sideElem.setAttribute("numDestinyToPower", String.valueOf(side.numDestinyToPower()));
                sideElem.setAttribute("numDestinyToAttrition", String.valueOf(side.numDestinyToAttrition()));
                sideElem.setAttribute("battleDamageRemaining", number(side.damageRemaining()));
                sideElem.setAttribute("battleAttritionRemaining", number(side.attritionRemaining()));
                sideElem.setAttribute("immuneToRemainingAttrition", String.valueOf(side.immuneToRemainingAttrition()));
                if (side.turn() != null) {
                    sideElem.setAttribute("go", "true");
                    sideElem.setAttribute("turn", side.turn());
                    sideElem.setAttribute("acted", String.join(",", side.acted()));
                    sideElem.setAttribute("passed", String.join(",", side.passed()));
                }
                eventElem.appendChild(sideElem);
            }
        }
        if (gameEvent.getAwaitingDecision() != null) {
            AwaitingDecision decision = gameEvent.getAwaitingDecision();
            eventElem.setAttribute("id", String.valueOf(decision.getAwaitingDecisionId()));
            eventElem.setAttribute("decisionType", decision.getDecisionType().name());
            if (decision.getText() != null) {
                eventElem.setAttribute("text", decision.getText());
            }
            for (Map.Entry<String, String[]> paramEntry : decision.getDecisionParameters().entrySet()) {
                for (String value : paramEntry.getValue()) {
                    Element decisionParam = doc.createElement("parameter");
                    decisionParam.setAttribute("name", paramEntry.getKey());
                    decisionParam.setAttribute("value", value);
                    eventElem.appendChild(decisionParam);
                }
            }
        }

        return eventElem;
    }

    /** One player's numbers in a game with more than two players (docs/multiplayer.md). */
    private static void setSeatAttributes(Element element, SeatStats seat) {
        element.setAttribute("forceGeneration", number(seat.forceGeneration()));
        element.setAttribute("raceTotal", number(seat.raceTotal()));
        element.setAttribute("politicsTotal", number(seat.politicsTotal()));
        element.setAttribute("sabaccTotal", number(seat.sabaccTotal()));
        if (seat.outOfGame())
            element.setAttribute("outOfGame", "true");
        if (seat.battle() != null) {
            element.setAttribute("battleRole", seat.battle().attacker() ? "attacker" : "defender");
            element.setAttribute("battlePower", number(seat.battle().power()));
            if (seat.battle().addedBattleDestiny() > 0)
                element.setAttribute("addedBattleDestiny", String.valueOf(seat.battle().addedBattleDestiny()));
            element.setAttribute("battleNumBattleDestiny", String.valueOf(seat.battle().numBattleDestiny()));
            element.setAttribute("battleNumDestinyToPower", String.valueOf(seat.battle().numDestinyToPower()));
            element.setAttribute("battleNumDestinyToAttrition", String.valueOf(seat.battle().numDestinyToAttrition()));
            element.setAttribute("battleDamageRemaining", number(seat.battle().damageRemaining()));
            element.setAttribute("battleAttritionRemaining", number(seat.battle().attritionRemaining()));
            element.setAttribute("immuneToRemainingAttrition", String.valueOf(seat.battle().immuneToRemainingAttrition()));
        }
        if (seat.duel() != null) {
            element.setAttribute("duelOrLightsaberCombatTotal", number(seat.duel().total()));
            element.setAttribute("duelOrLightsaberCombatNumDestiny", String.valueOf(seat.duel().numDestiny()));
        }
    }

    private static String number(float value) {
        return GuiUtils.formatAsString(value, true);
    }
}
