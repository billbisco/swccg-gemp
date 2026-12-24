package com.gempukku.swccgo.cards.set2281.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.cards.Vb89VersionAsserts.assertSameCard;
import static com.gempukku.swccgo.cards.Vb89VersionAsserts.assertVersion;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Sonic Bombardment: original version of 1281_17 (Virtual Block 8.1 release sheet (2012-05-11)). Anything Goes only. */
public class Card_2281_017_Tests {
    @Test
    public void SonicBombardmentVersionIdentityAndText() {
        assertVersion("2281_17", "1281_17", "Sonic Bombardment",
                "Once per game ▲ a prison. OR Use 1 Force to ▲ a non-droid assassin (or slaver) of ability < 5. OR During battle involving an assassin, opponent's battle destiny draws are -1. OR Cancel opponent's attempt to modify the power of a starfighter piloted by your alien.",
                "", java.time.LocalDate.of(2012, 5, 11), java.time.LocalDate.of(2012, 7, 21));
        assertSameCard("2281_17", "1281_17");
    }

    private VirtualTableScenario GetGameplayScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("biggs", "1_3");
                }},
                new HashMap<>() {{
                    put("sonic", "2281_17");
                    put("sonic2", "2281_17");
                    put("tower", "5_172");
                    put("dungeon", "6_164");
                    put("rodian", "2_104");
                    put("dannik", "2_84");
                    put("ig88", "4_101");
                    put("slaver", "1281_4");
                    put("vader", "1_168");
                    put("tarkin", "1_171");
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
    public void SonicBombardmentStatsIconsAndKeywordsAreCorrect() {
        var scn = GetGameplayScenario();
        var card = scn.GetDSCard("sonic").getBlueprint();

        assertEquals("Sonic Bombardment", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
            add(Icon.LEGACY_BLOCK_8);
        }});
    }

    @Test
    public void SonicBombardmentTakesAPrisonIntoHandOnlyOncePerGame() {
        var scn = GetGameplayScenario();
        var sonic = scn.GetDSCard("sonic");
        var sonic2 = scn.GetDSCard("sonic2");
        var tower = scn.GetDSCard("tower");

        scn.StartGame();
        scn.MoveCardsToDSHand(sonic, sonic2);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        assertTrue(scn.DSCardPlayAvailable(sonic2, "Take a prison into hand"));
        scn.MoveCardsToTopOfDSReserveDeck(tower, scn.GetDSCard("dungeon"), scn.GetDSCard("rodian"));
        scn.DSPlayCard(sonic, "Take a prison into hand");
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose card to take into hand");
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(tower);
        scn.PassAllResponses();

        assertInHand(tower);

        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(1);
        assertFalse(scn.DSCardPlayAvailable(sonic2, "Take a prison into hand"));
        assertTrue(scn.DSCardPlayAvailable(sonic2, "Take an assassin or slaver into hand"));
    }

    @Test
    public void SonicBombardmentUsesOneForceToTakeANonDroidAssassinOrSlaver() {
        var scn = GetGameplayScenario();
        var sonic = scn.GetDSCard("sonic");
        var rodian = scn.GetDSCard("rodian");

        scn.StartGame();
        scn.MoveCardsToDSHand(sonic);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DrainDSForcePileTo(1);
        scn.MoveCardsToTopOfDSReserveDeck(rodian, scn.GetDSCard("dannik"), scn.GetDSCard("slaver"), scn.GetDSCard("ig88"), scn.GetDSCard("vader"));
        scn.DSPlayCard(sonic, "Take an assassin or slaver into hand");
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSForcePileCount());
        scn.DSExpectDecision("Choose card to take into hand");
        assertEquals(3, scn.DSGetSelectableCount());
        scn.DSChooseCard(rodian);
        scn.PassAllResponses();

        assertInHand(rodian);
    }

    @Test
    public void SonicBombardmentCannotTakeAnAssassinWithoutForce() {
        var scn = GetGameplayScenario();
        var sonic = scn.GetDSCard("sonic");

        scn.StartGame();
        scn.MoveCardsToDSHand(sonic);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DrainDSForcePileTo(0);
        scn.SkipToPhase(Phase.DEPLOY);

        assertFalse(scn.DSCardPlayAvailable(sonic, "Take an assassin or slaver into hand"));
        assertTrue(scn.DSCardPlayAvailable(sonic, "Take a prison into hand"));
    }

    @Test
    public void SonicBombardmentSubtractsOneFromOpponentsBattleDestinyDrawsInBattleInvolvingAnAssassin() {
        var scn = GetGameplayScenario();
        var sonic = scn.GetDSCard("sonic");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("rodian"), scn.GetDSCard("tarkin"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(sonic);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.DSPlayCard(sonic, "Affect opponent's battle destiny draws");
        scn.PassAllResponses();
        scn.PrepareLSDestiny(5);
        scn.PrepareDSDestiny(5);
        scn.SkipToEndOfPowerSegment(true);

        assertEquals(4, scn.GetLSTotalDestiny());
        assertEquals(5, scn.GetDSTotalDestiny());
    }

    @Test
    public void SonicBombardmentDoesNotAffectABattleWithoutAnAssassin() {
        var scn = GetGameplayScenario();
        var sonic = scn.GetDSCard("sonic");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(sonic);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);

        assertFalse(scn.DSCardPlayAvailable(sonic, "Affect opponent's battle destiny draws"));
    }

}
