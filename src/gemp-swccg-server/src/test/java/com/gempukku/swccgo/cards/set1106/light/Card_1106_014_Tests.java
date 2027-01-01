package com.gempukku.swccgo.cards.set1106.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1106_014_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leiaof", "1106_14");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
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
    public void LeiaOfAlderaanStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("leiaof").getBlueprint();

        assertEquals("Leia Of Alderaan", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
        }});
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_6, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void LeiaOfAlderaanDeploysOnLeia() {
        var scn = GetScenario();
        var leiaof = scn.GetLSCard("leiaof");
        var leia = scn.GetLSCard("leia");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, leia);
        scn.AttachCardsTo(leia, leiaof);
        assertInZone(Zone.ATTACHED, leiaof);
        assertEquals(leia, leiaof.getAttachedTo());
    }

    protected VirtualTableScenario GetFullScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("alderaan", "1106_14");
                    put("leia", "1_17");
                    put("dice", "1_7");
                    put("luke", "1_19");
                    put("pilot", "1_27");
                    put("scout", "1230_75");
                }},
                new HashMap<>() {{
                    put("motti", "1_164");
                    put("vader", "1_168");
                    put("baskol", "12_98");
                    put("baskol2", "12_98");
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
    public void LeiaOfAlderaanDeploysOnLeiaButNotOnAnotherFemale() {
        var scn = GetFullScenario();
        var alderaan = scn.GetLSCard("alderaan");
        var leia = scn.GetLSCard("leia");
        var dice = scn.GetLSCard("dice");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, leia, dice);
        int before = scn.GetPower(leia);
        scn.MoveCardsToLSHand(alderaan);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(alderaan));
        scn.LSPlayCard(alderaan);
        assertTrue(scn.LSHasCardChoiceAvailable(leia));
        assertTrue(scn.LSHasCardChoiceNotAvailable(dice));
        scn.LSChooseCard(leia);
        scn.PassAllResponses();
        assertEquals(leia, alderaan.getAttachedTo());
        // no longer power +2 on Leia
        assertEquals(before, scn.GetPower(leia));
    }

    @Test
    public void LeiaOfAlderaanYourUniqueRebelsDeployMinusOneToSameLocationOnly() {
        var scn = GetFullScenario();
        var alderaan = scn.GetLSCard("alderaan");
        var leia = scn.GetLSCard("leia");
        var luke = scn.GetLSCard("luke");
        var pilot = scn.GetLSCard("pilot");
        var site = scn.GetLSStartingLocation();
        var other = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, leia);
        float lukeBase = deployCostTo(scn, luke, site);
        float pilotBase = deployCostTo(scn, pilot, site);
        float lukeOther = deployCostTo(scn, luke, other);
        scn.AttachCardsTo(leia, alderaan);
        assertEquals(lukeBase - 1, deployCostTo(scn, luke, site), scn.epsilon);
        assertEquals(pilotBase, deployCostTo(scn, pilot, site), scn.epsilon);
        assertEquals(lukeOther, deployCostTo(scn, luke, other), scn.epsilon);
    }

    @Test
    public void LeiaOfAlderaanAddsOneToImmunityOfYourUniqueRebelsAtSameLocation() {
        var scn = GetFullScenario();
        var alderaan = scn.GetLSCard("alderaan");
        var leia = scn.GetLSCard("leia");
        var scout = scn.GetLSCard("scout");
        var pilot = scn.GetLSCard("pilot");
        var site = scn.GetLSStartingLocation();
        var other = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, leia, scout);
        float before = immunity(scn, scout);
        assertTrue(before > 0);
        scn.AttachCardsTo(leia, alderaan);
        assertEquals(before + 1, immunity(scn, scout), scn.epsilon);
        // a non-unique Rebel is not affected
        scn.MoveCardsToLocation(site, pilot);
        assertEquals(0, immunity(scn, pilot), scn.epsilon);
        // not at a different location
        scn.MoveCardsToLocation(other, scout);
        assertEquals(before, immunity(scn, scout), scn.epsilon);
    }

    @Test
    public void LeiaOfAlderaanDarkSideRepublicCharactersAreDeployPlusTwoAndForfeitMinusTwo() {
        var scn = GetFullScenario();
        var alderaan = scn.GetLSCard("alderaan");
        var leia = scn.GetLSCard("leia");
        var baskol = scn.GetDSCard("baskol");
        var baskol2 = scn.GetDSCard("baskol2");
        var motti = scn.GetDSCard("motti");
        var site = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, leia);
        scn.MoveCardsToLocation(dsSite, baskol, motti);
        float deployBase = deployCostTo(scn, baskol2, dsSite);
        float mottiDeployBase = scn.GetDeployCost(motti);
        int forfeitBase = scn.GetForfeit(baskol);
        int mottiForfeit = scn.GetForfeit(motti);
        scn.AttachCardsTo(leia, alderaan);
        assertEquals(deployBase + 2, deployCostTo(scn, baskol2, dsSite), scn.epsilon);
        assertEquals(forfeitBase - 2, scn.GetForfeit(baskol));
        assertEquals(mottiForfeit, scn.GetForfeit(motti));
        assertEquals(mottiDeployBase, scn.GetDeployCost(motti), scn.epsilon);
    }

    @Test
    public void LeiaOfAlderaanHasNoLeaderCancelAction() {
        var scn = GetFullScenario();
        var alderaan = scn.GetLSCard("alderaan");
        var leia = scn.GetLSCard("leia");
        var motti = scn.GetDSCard("motti");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, leia, motti);
        scn.AttachCardsTo(leia, alderaan);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        assertFalse(scn.LSCardActionAvailable(alderaan, "Cancel a leader's game text"));
    }

    private float deployCostTo(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl target) {
        return scn.game().getModifiersQuerying().getDeployCost(
                scn.gameState(), card, card, target, false, null, false, 0, null, false);
    }

    private float immunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    protected VirtualTableScenario GetScenarioWithOtherCards() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leiaof", "1106_14");
                    put("leia", "1_17");
                    put("dodonna", "1_10");
                    put("obiwan", "1_21");
                    put("momaw", "1_20");
                    put("padme", "11_8");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("moe", "12_97");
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

    private VirtualTableScenario withLeiaOfAlderaanAtYourSite() {
        var scn = GetScenarioWithOtherCards();
        var leia = scn.GetLSCard("leia");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), leia);
        scn.AttachCardsTo(leia, scn.GetLSCard("leiaof"));
        return scn;
    }

    @Test
    public void LeiaOfAlderaanOtherCharactersDoNotDeployForLess() {
        var scn = withLeiaOfAlderaanAtYourSite();
        scn.MoveCardsToLSHand(scn.GetLSCard("momaw"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(1);
        scn.DrainLSForcePileTo(1);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("momaw")));
    }

    @Test
    public void LeiaOfAlderaanDoesNotAffectDarkImperials() {
        var scn = withLeiaOfAlderaanAtYourSite();
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        assertEquals(vader.getBlueprint().getForfeit(), scn.GetForfeit(vader), scn.epsilon);
    }
}
