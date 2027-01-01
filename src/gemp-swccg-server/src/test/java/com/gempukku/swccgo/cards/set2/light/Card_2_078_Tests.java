package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_2_078_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("gun", "2_78");
                    put("jawa", "1_12");
                    put("luke", "1_19");
                    put("lin", "1_18");
                }},
                new HashMap<>() {{
                    put("droid", "1_192");
                    put("bossk", "4_92");
                    put("stormtrooper", "1_194");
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
    public void JawaIonGunStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("gun").getBlueprint();

        assertEquals("Jawa Ion Gun", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JAWA_WEAPON);
        }});
    }

    private int forceUsedToDeployOn(VirtualTableScenario scn, String name) {
        var gun = scn.GetLSCard("gun");
        var lin = scn.GetLSCard("lin");
        var bearer = scn.GetLSCard(name);

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), bearer, lin);
        scn.MoveCardsToLSHand(gun);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(gun);
        assertTrue(scn.LSHasCardChoiceNotAvailable(lin));
        scn.LSChooseCard(bearer);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(bearer, gun));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void JawaIonGunDeploysOnJawaForOneOrWarriorForThree() {
        var scn = GetScenario();
        assertEquals(1, forceUsedToDeployOn(scn, "jawa"));
        assertEquals(3, forceUsedToDeployOn(GetScenario(), "luke"));
    }

    private void fireAt(VirtualTableScenario scn, PhysicalCardImpl target, int destiny) {
        var gun = scn.GetLSCard("gun");
        var jawa = scn.GetLSCard("jawa");
        var luke = scn.GetLSCard("luke");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, jawa, luke, target, stormtrooper);
        scn.AttachCardsTo(jawa, gun);
        scn.LSActivateForceCheat(2);
        scn.StartBattleAndSkipToWeaponsSegment(site);
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(gun, "Fire");
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void JawaIonGunStealsDroidWhenDestinyPlusOneExceedsForfeit() {
        var scn = GetScenario();
        var droid = scn.GetDSCard("droid");
        int forfeit = droid.getBlueprint().getForfeit().intValue();

        fireAt(scn, droid, forfeit);
        assertEquals(VirtualTableScenario.LS, droid.getOwner());

        var scn2 = GetScenario();
        fireAt(scn2, scn2.GetDSCard("droid"), forfeit - 1);
        assertEquals(VirtualTableScenario.DS, scn2.GetDSCard("droid").getOwner());
    }

    @Test
    public void JawaIonGunExcludesNondroidCharacterFromBattleOnlyWhenDestinyEqualsDefenseValue() {
        var scn = GetScenario();
        var bossk = scn.GetDSCard("bossk");

        fireAt(scn, bossk, 2);
        assertFalse(scn.IsParticipatingInBattle(bossk));

        var scn2 = GetScenario();
        fireAt(scn2, scn2.GetDSCard("bossk"), 3);
        assertTrue(scn2.IsParticipatingInBattle(scn2.GetDSCard("bossk")));
    }
}
