package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.WidenIncomKoensayrScopeModifier;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Incom Corporation (7_66). E12: Systems Will Slip Through Your Fingers (V) widens the ship filter.
 * Hidden Base (V) is not on this branch; tests apply WidenIncomKoensayrScopeModifier ad-hoc.
 */
public class Card_7_066_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("incom", "7_66");
                    put("warRoom", "1_139");
                    put("yavin4", "1_135");
                    put("jungle", "1_137");
                    put("xwing", "1_146");
                    put("ywing", "1_147");
                    put("speeder", "3_69");
                    put("system", "1_122");
                    put("t16", "2_75");
                    put("squadron", "7_150");
                    put("cantina", "1_128");
                    put("briefing", "2_67");
                    put("other", "1_61");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("alter", "1_234");
                    put("vader", "1_168");
                }},
                10, 10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void IncomCorporationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("incom").getBlueprint();
        
        assertEquals("Incom Corporation", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    @Test
    public void IncomCorporationReplacesAbility1PilotsOnXwingsAndT47sButNotYwings() {
        var scn = GetScenario();
        var incom = scn.GetLSCard("incom");
        var warRoom = scn.GetLSCard("warRoom");
        var yavin4 = scn.GetLSCard("yavin4");
        var jungle = scn.GetLSCard("jungle");
        var xwing = scn.GetLSCard("xwing");
        var ywing = scn.GetLSCard("ywing");
        var speeder = scn.GetLSCard("speeder");

        scn.StartGame();
        scn.MoveLocationToTable(yavin4);
        scn.MoveLocationToTable(warRoom);
        scn.MoveLocationToTable(jungle);
        scn.AttachCardsTo(warRoom, incom);
        scn.MoveCardsToLocation(yavin4, xwing, ywing);
        scn.MoveCardsToLocation(jungle, speeder);

        assertFalse(WidenIncomKoensayrScopeModifier.isActive(scn.game(), incom));
        // X-wing printed 3 +1; Y-wing printed 2 (not in printed Incom filter); T-47 printed 3 +1.
        assertEquals(4, scn.GetPower(xwing), scn.epsilon);
        assertEquals(2, scn.GetPower(ywing), scn.epsilon);
        assertEquals(4, scn.GetPower(speeder), scn.epsilon);
    }

    @Test
    public void IncomCorporationWithWidenAffectsNonUniqueYwingsAndStillAffectsT47s() {
        var scn = GetScenario();
        var incom = scn.GetLSCard("incom");
        var warRoom = scn.GetLSCard("warRoom");
        var yavin4 = scn.GetLSCard("yavin4");
        var jungle = scn.GetLSCard("jungle");
        var xwing = scn.GetLSCard("xwing");
        var ywing = scn.GetLSCard("ywing");
        var speeder = scn.GetLSCard("speeder");

        scn.StartGame();
        scn.MoveLocationToTable(yavin4);
        scn.MoveLocationToTable(warRoom);
        scn.MoveLocationToTable(jungle);
        scn.AttachCardsTo(warRoom, incom);
        scn.MoveCardsToLocation(yavin4, xwing, ywing);
        scn.MoveCardsToLocation(jungle, speeder);
        scn.ApplyAdHocModifier(new WidenIncomKoensayrScopeModifier(warRoom));
        scn.SkipToPhase(Phase.CONTROL);

        assertTrue(WidenIncomKoensayrScopeModifier.isActive(scn.game(), incom));
        assertEquals(4, scn.GetPower(xwing), scn.epsilon);
        // Widen is the only reason the Y-wing gets +1.
        assertEquals(3, scn.GetPower(ywing), scn.epsilon);
        assertEquals(4, scn.GetPower(speeder), scn.epsilon);
    }

    private void SetUpYavin(VirtualTableScenario scn) {
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin4"));
        scn.MoveLocationToTable(scn.GetLSCard("warRoom"));
        scn.MoveLocationToTable(scn.GetLSCard("jungle"));
        scn.MoveCardsToLSHand(scn.GetLSCard("incom"));
    }

    @Test
    public void IncomCorporationDeploysOnlyOnARebelBaseInteriorSiteAndGivesAbilityAndPower() {
        var scn = GetScenario();
        //test1: before, the X-wing has ability 1 and power 3
        //test2: only the interior Yavin 4 site, not the exterior one nor an interior site of another planet
        //test3: X-wing and T-16 have ability-2 pilots and power +1
        //test4: X-wing Assault Squadron is not changed

        var incom = scn.GetLSCard("incom");
        var warRoom = scn.GetLSCard("warRoom");
        var jungle = scn.GetLSCard("jungle");
        var cantina = scn.GetLSCard("cantina");
        var yavin4 = scn.GetLSCard("yavin4");
        var xwing = scn.GetLSCard("xwing");
        var t16 = scn.GetLSCard("t16");
        var squadron = scn.GetLSCard("squadron");
        var system = scn.GetLSCard("system");

        SetUpYavin(scn);
        scn.MoveLocationToTable(cantina);
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(yavin4, xwing);
        scn.MoveCardsToLocation(jungle, t16);
        scn.MoveCardsToLocation(system, squadron);
        float squadronPower = scn.GetPower(squadron);
        float t16Power = scn.GetPower(t16);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertEquals(1, scn.GetLSAbilityAtLocation(yavin4)); //test1
        assertEquals(3, scn.GetPower(xwing)); //test1
        scn.LSDeployCard(incom);
        assertTrue(scn.LSHasCardChoiceAvailable(warRoom)); //test2
        assertTrue(scn.LSHasCardChoicesNotAvailable(jungle, cantina)); //test2
        scn.LSChooseCard(warRoom);
        scn.PassAllResponses();

        assertTrue(scn.IsAttachedTo(warRoom, incom));
        assertEquals(2, scn.GetLSAbilityAtLocation(yavin4)); //test3
        assertEquals(4, scn.GetPower(xwing)); //test3
        assertEquals(2, scn.GetLSAbilityAtLocation(jungle)); //test3
        assertEquals(t16Power + 1, scn.GetPower(t16), scn.epsilon); //test3
        assertEquals(3, scn.GetLSAbilityAtLocation(system)); //test4
        assertEquals(squadronPower, scn.GetPower(squadron), scn.epsilon); //test4
    }

    @Test
    public void IncomCorporationIsCanceledIfOpponentControlsTheSite() {
        var scn = GetScenario();
        //test1: opponent there with you does not control it
        //test2: opponent alone does

        var incom = scn.GetLSCard("incom");
        var warRoom = scn.GetLSCard("warRoom");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");

        SetUpYavin(scn);
        scn.AttachCardsTo(warRoom, incom);
        scn.MoveCardsToLocation(warRoom, luke, trooper);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.IsAttachedTo(warRoom, incom)); //test1

        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, incom); //test2
    }

    @Test
    public void IncomCorporationIsImmuneToAlter() {
        var scn = GetScenario();

        var incom = scn.GetLSCard("incom");
        var alter = scn.GetDSCard("alter");
        var other = scn.GetLSCard("other");

        SetUpYavin(scn);
        scn.AttachCardsTo(scn.GetLSCard("warRoom"), incom);
        scn.MoveCardsToDSSideOfTable(other);
        scn.MoveCardsToDSHand(alter);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(alter);
        assertTrue(scn.DSHasCardChoiceAvailable(other));
        assertTrue(scn.DSHasCardChoiceNotAvailable(incom));
    }
}
