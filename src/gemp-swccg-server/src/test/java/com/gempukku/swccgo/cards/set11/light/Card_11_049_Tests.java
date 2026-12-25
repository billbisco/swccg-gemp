package com.gempukku.swccgo.cards.set11.light;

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

/** Qui-Gon Jinn's Lightsaber */
public class Card_11_049_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "11_49"); // Qui-Gon Jinn's Lightsaber
                    put("quigon", "11_10"); // Qui-Gon Jinn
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
    public void QuiGonJinnsLightsaberStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Qui-Gon Jinn's Lightsaber", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LIGHTSABER);
        }});
        assertTrue(card.hasPersona(Persona.QUIGON_JINNS_LIGHTSABER));
    }

    @Test
    public void QuiGonJinnsLightsaberDeploysOnlyOnQuiGon() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var quigon = scn.GetLSCard("quigon");
        var luke = scn.GetLSCard("luke");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, quigon, luke);
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(card);
        assertTrue(scn.LSHasCardChoiceNotAvailable(luke));
        scn.LSChooseCard(quigon);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(quigon, card));
    }

    @Test
    public void QuiGonJinnsLightsaberMayAddOneToForceDrainWherePresent() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var quigon = scn.GetLSCard("quigon");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, quigon);
        scn.AttachCardsTo(quigon, card);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(dsSite);
        scn.DSPass();
        scn.LSUseCardAction(card, "Add 1 to Force drain");
        scn.PassAllResponses();
        assertEquals(scn.GetDSIconsOnLocation(dsSite) + 1, scn.GetForceDrainTotal());
    }

    @Test
    public void QuiGonJinnsLightsaberLeavesForceDrainUnchangedWhenDeclined() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var quigon = scn.GetLSCard("quigon");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, quigon);
        scn.AttachCardsTo(quigon, card);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(dsSite);
        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(card, "Add 1 to Force drain"));
        scn.LSPass();
        scn.PassForceDrainStartResponses();
        assertEquals(scn.GetDSIconsOnLocation(dsSite), scn.GetForceDrainTotal());
    }

    @Test
    public void QuiGonJinnsLightsaberHitsAndResetsForfeitToZeroWhenTotalOfTwoDestinyExceedsDefenseValue() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var quigon = scn.GetLSCard("quigon");
        var trooper = scn.GetDSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, quigon, vader, trooper);
        scn.AttachCardsTo(quigon, card);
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
    public void QuiGonJinnsLightsaberMissesWhenTotalOnlyEqualsDefenseValue() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var quigon = scn.GetLSCard("quigon");
        var trooper = scn.GetDSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, quigon, vader, trooper);
        scn.AttachCardsTo(quigon, card);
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
    public void QuiGonJinnsLightsaberMayTargetCreature() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var quigon = scn.GetLSCard("quigon");
        var wampa = scn.GetDSCard("wampa");
        var cave = scn.GetDSCard("cave");

        scn.StartGame();
        scn.MoveLocationToTable(cave);
        scn.MoveCardsToLocation(cave, quigon);
        scn.AttachCardsTo(quigon, card);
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
