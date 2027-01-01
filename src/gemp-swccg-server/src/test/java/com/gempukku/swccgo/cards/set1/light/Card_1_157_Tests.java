package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Obi-Wan's Lightsaber */
public class Card_1_157_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_157"); // Obi-Wan's Lightsaber
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                    put("vader", "1_168"); // Darth Vader
                    put("wampa", "3_93"); // Wampa
                    put("cave", "3_150"); // Hoth: Wampa Cave (7th Marker)
                }},
                20, 20,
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
    public void ObiWansLightsaberStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Obi-Wan's Lightsaber", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LIGHTSABER);
        }});
        assertTrue(card.hasPersona(Persona.OBIWANS_LIGHTSABER));
    }

    @Test
    public void ObiWansLightsaberDeploysOnlyOnObiWan() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var obi = scn.GetLSCard("obi");
        var luke = scn.GetLSCard("luke");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, obi, luke);
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(card);
        assertTrue(scn.LSHasCardChoiceNotAvailable(luke));
        scn.LSChooseCard(obi);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(obi, card));
    }

    @Test
    public void ObiWansLightsaberMayAddOneToForceDrainWherePresent() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var obi = scn.GetLSCard("obi");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, obi);
        scn.AttachCardsTo(obi, card);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(dsSite);
        scn.DSPass();
        scn.LSUseCardAction(card, "Add 1 to Force drain");
        scn.PassAllResponses();
        assertEquals(scn.GetDSIconsOnLocation(dsSite) + 1, scn.GetForceDrainTotal());
    }

    @Test
    public void ObiWansLightsaberLeavesForceDrainUnchangedWhenDeclined() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var obi = scn.GetLSCard("obi");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, obi);
        scn.AttachCardsTo(obi, card);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(dsSite);
        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(card, "Add 1 to Force drain"));
        scn.LSPass();
        scn.PassForceDrainStartResponses();
        assertEquals(scn.GetDSIconsOnLocation(dsSite), scn.GetForceDrainTotal());
    }

    @Test
    public void ObiWansLightsaberHitsForFreeAndResetsForfeitToZeroWhenTotalOfTwoDestinyExceedsDefenseValue() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var obi = scn.GetLSCard("obi");
        var trooper = scn.GetDSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, obi, vader, trooper);
        scn.AttachCardsTo(obi, card);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(4);
        scn.LSStartBattleAndSkipToWeaponsSegment(lsSite);
        scn.PrepareLSDestiny(3);
        scn.PrepareLSDestiny(4);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(card, "Fire");
        assertTrue(scn.LSHasCardChoicesAvailable(vader, trooper));
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        assertTrue(vader.isHit());
        assertEquals(0, scn.GetForfeit(vader));
    }

    @Test
    public void ObiWansLightsaberMissesWhenTotalOnlyEqualsDefenseValue() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var obi = scn.GetLSCard("obi");
        var trooper = scn.GetDSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, obi, vader, trooper);
        scn.AttachCardsTo(obi, card);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(4);
        scn.LSStartBattleAndSkipToWeaponsSegment(lsSite);
        scn.PrepareLSDestiny(2);
        scn.PrepareLSDestiny(4);
        scn.LSUseCardAction(card, "Fire");
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(vader.isHit());
        assertEquals(8, scn.GetForfeit(vader));
    }

    @Test
    public void ObiWansLightsaberMayTargetCreature() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var obi = scn.GetLSCard("obi");
        var wampa = scn.GetDSCard("wampa");
        var cave = scn.GetDSCard("cave");

        scn.StartGame();
        scn.MoveLocationToTable(cave);
        scn.MoveCardsToLocation(cave, obi);
        scn.AttachCardsTo(obi, card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToLocation(cave, wampa);
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureLSForcePile(4);
        scn.LSUseCardAction(cave, "attack");
        scn.PassAllResponses();
        scn.PrepareLSDestiny(3);
        scn.PrepareLSDestiny(4);
        scn.LSUseCardAction(card, "Fire");
        scn.LSChooseCard(wampa);
        scn.PassAllResponses();
        assertTrue(wampa.isHit());
    }
}
