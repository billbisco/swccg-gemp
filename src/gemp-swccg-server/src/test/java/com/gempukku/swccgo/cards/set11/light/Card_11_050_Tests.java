package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_11_050_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("saber", "11_50");
                    put("quigon", "11_10");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("atst", "8_171");
                    put("maul", "11_54");
                    put("mynock", "4_110");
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
        var card = scn.GetLSCard("saber").getBlueprint();

        assertEquals("Qui-Gon Jinn's Lightsaber", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{ add(Persona.QUIGON_JINNS_LIGHTSABER); }});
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
    }

    private void Arm(VirtualTableScenario scn) {
        var saber = scn.GetLSCard("saber");
        var quigon = scn.GetLSCard("quigon");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), quigon);
        scn.AttachCardsTo(quigon, saber);
    }

    private void FireAtVader(VirtualTableScenario scn, int destiny1, int destiny2) {
        var saber = scn.GetLSCard("saber");
        var vader = scn.GetDSCard("vader");
        var atst = scn.GetDSCard("atst");
        Arm(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader, atst);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DrainLSForcePileTo(0);
        scn.PrepareLSDestiny(destiny1);
        scn.PrepareLSDestiny(destiny2);
        scn.LSUseCardAction(saber, "Fire");
        assertTrue(scn.LSHasCardChoiceAvailable(vader));
        assertTrue(scn.LSHasCardChoiceNotAvailable(atst));
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
    }

    @Test
    public void QuiGonJinnsLightsaberDeploysOnlyOnQuiGonForFree() {
        var scn = GetScenario();
        var saber = scn.GetLSCard("saber");
        var quigon = scn.GetLSCard("quigon");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), quigon, luke);
        scn.MoveCardsToLSHand(saber);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(saber);
        assertTrue(scn.LSHasCardChoiceAvailable(quigon));
        assertTrue(scn.LSHasCardChoiceNotAvailable(luke));
        scn.LSChooseCard(quigon);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(quigon, saber));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void QuiGonJinnsLightsaberMayAddOneToForceDrainWherePresent() {
        var scn = GetScenario();
        var saber = scn.GetLSCard("saber");

        Arm(scn);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetDSStartingLocation());
        scn.DSPass();
        scn.LSUseCardAction(saber, "Add 1 to Force drain");
        scn.PassAllResponses();
        assertEquals(2, scn.GetForceDrainTotal());
    }

    @Test
    public void QuiGonJinnsLightsaberDoesNotAddToForceDrainElsewhere() {
        var scn = GetScenario();
        var saber = scn.GetLSCard("saber");
        var luke = scn.GetLSCard("luke");

        Arm(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetLSStartingLocation());
        scn.DSPass();
        assertFalse(scn.LSAnyActionsAvailable() && scn.LSCardActionAvailable(saber));
    }

    @Test
    public void QuiGonJinnsLightsaberHitsAndResetsForfeitToZeroWhenTotalOfTwoDestinyIsMoreThanDefenseValue() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");

        FireAtVader(scn, 3, 4);
        assertTrue(vader.isHit());
        assertEquals(0, scn.GetForfeit(vader));
    }

    @Test
    public void QuiGonJinnsLightsaberMissesWhenTotalOfTwoDestinyEqualsDefenseValue() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");

        FireAtVader(scn, 3, 3);
        assertFalse(vader.isHit());
        assertEquals(8, scn.GetForfeit(vader));
    }

    @Test
    public void QuiGonJinnsLightsaberMayTargetCreature() {
        var scn = GetScenario();
        var saber = scn.GetLSCard("saber");
        var mynock = scn.GetDSCard("mynock");

        Arm(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), mynock);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(scn.GetDSStartingLocation(), "attack");
        scn.PassAllResponses();
        scn.PrepareLSDestiny(7);
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(saber, "Fire");
        scn.LSChooseCard(mynock);
        scn.PassAllResponses();
        assertTrue(mynock.isHit());
    }
}
