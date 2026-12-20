"""Adds the language keys and sound definitions of 1.8.0 (the fifth phase, her last end, the epilogue).

Idempotent: run again after editing the tables below.  python3 tools/gen_sundered_lang.py
"""
import json
import os

BASE = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'assets', 'deathgoddess')

SOUNDS = {
    # name: (english subtitle, russian subtitle)
    'sky_tear': ('The sky is torn apart', 'Небо рвётся надвое'),
    'totem_burn': ('A totem burns away', 'Тотем сгорает'),
    'finger_snap': ('Fingers snap', 'Щелчок пальцев'),
    'heart_stone': ('A heart turns to stone', 'Сердце обращается в камень'),
    'sky_hands': ('Hands descend from the sky', 'С неба опускаются руки'),
    'hand_slam': ('A vast hand strikes the ground', 'Исполинская рука бьёт о землю'),
    'giant_rise': ('Something vast takes shape', 'Нечто исполинское обретает форму'),
    'shard_tear': ('A piece of the sky breaks loose', 'От неба откалывается кусок'),
    'shard_impact': ('The sky hits the ground', 'Небо падает на землю'),
    'beam_open': ('The eye looks down', 'Око опускает взгляд'),
    'beam_hum': ('A gaze burns', 'Взор обжигает'),
    'last_light': ('The Goddess of Death goes out', 'Богиня Смерти угасает'),
}

EN = {
    'entity.deathgoddess.sky_hand': 'Hand from the Sky',
    'entity.deathgoddess.sky_shard': 'Shard of the Sky',
    'entity.deathgoddess.eye_beam': 'Gaze of the Beyond',
    'warning.deathgoddess.strike_of_life_and_death': 'STRIKE OF LIFE AND DEATH',
    'warning.deathgoddess.strike_of_life_and_death.sub': 'Watch the sky. Her hands keep the beat',
    'warning.deathgoddess.punishment_of_the_five': 'PUNISHMENT OF THE FIVE',
    'warning.deathgoddess.punishment_of_the_five.sub': 'Stand between the fingers. Then run for the edge',
    'warning.deathgoddess.gaze_of_the_beyond': 'GAZE OF THE BEYOND',
    'warning.deathgoddess.gaze_of_the_beyond.sub': 'Do not let it rest on you',
    'cinematic.deathgoddess.stone_heart': 'Half of your heart is stone now.',
    'message.deathgoddess.totems_burnt': 'Nothing here may cheat death. Your totems burn.',
    'epilogue.deathgoddess.title': 'THE GODDESS OF DEATH IS DEAD',
    'epilogue.deathgoddess.1': 'She did not fall the way mortal things fall.\nShe went out, as a candle goes out in a room\nwhere no one had noticed it was the only light.',
    'epilogue.deathgoddess.2': 'Limbo will never be the same again.\nIt was built around a single certainty:\nthat everything which enters, one day, leaves.\nYou have killed the certainty.',
    'epilogue.deathgoddess.3': 'Death, as it was once understood, no longer exists.\nThe door she kept is still there.\nNo one is standing at it any more.',
    'epilogue.deathgoddess.4': 'What waits for you now, after your last breath?\nNot her hands. Not her veil. Not her threads.\nSomething else. Or nothing. Or you, again, forever.\nNo one is left who knows.',
    'epilogue.deathgoddess.5': 'What becomes of a world in which nothing can truly end?\nDo wounds still close, when they have no reason to hurry?\nWhat is a promise worth, when no one can die before keeping it?\nWhat is love worth, when it no longer has to be brave?',
    'epilogue.deathgoddess.6': 'The old were promised rest.\nThe grieving were promised a meeting.\nThe cruel were promised a reckoning.\nShe was the one who promised. Who keeps those promises now?',
    'epilogue.deathgoddess.7': 'Perhaps death was never the enemy.\nPerhaps it was the edge that gave everything its shape,\nthe silence that let the music be heard.\nYou will find out. You, of all people, have the time.',
    'epilogue.deathgoddess.8': 'Somewhere beyond the torn sky, an eye has closed.\nIt may open again. It may belong to whatever comes next.\nIt watched you do this, and it did not stop you.\nAsk yourself why.',
    'epilogue.deathgoddess.9': 'Limbo is quiet now.\nIt is waiting to learn what it has become.\nSo are you.',
    'epilogue.deathgoddess.end': 'Even eternity ends.\nWhat begins after it is yours to answer for.',
    'epilogue.deathgoddess.credits.name': 'GODDESS OF DEATH',
    'epilogue.deathgoddess.credits.author': 'A mod by DENTOMAS102',
    'epilogue.deathgoddess.credits.thanks': 'Thank you for playing.',
    'epilogue.deathgoddess.skip': 'Esc - leave',
}

RU = {
    'entity.deathgoddess.sky_hand': 'Рука с небес',
    'entity.deathgoddess.sky_shard': 'Осколок неба',
    'entity.deathgoddess.eye_beam': 'Взор Запределья',
    'warning.deathgoddess.strike_of_life_and_death': 'УДАР ЖИЗНИ И СМЕРТИ',
    'warning.deathgoddess.strike_of_life_and_death.sub': 'Следите за небом. Её руки отбивают ритм',
    'warning.deathgoddess.punishment_of_the_five': 'КАРА ПЯТЕРЫХ',
    'warning.deathgoddess.punishment_of_the_five.sub': 'Встаньте между пальцами. Потом бегите к краю',
    'warning.deathgoddess.gaze_of_the_beyond': 'ВЗОР ЗАПРЕДЕЛЬЯ',
    'warning.deathgoddess.gaze_of_the_beyond.sub': 'Не дайте ему задержаться на вас',
    'cinematic.deathgoddess.stone_heart': 'Половина вашего сердца теперь камень.',
    'message.deathgoddess.totems_burnt': 'Здесь никому не обмануть смерть. Ваши тотемы сгорают.',
    'epilogue.deathgoddess.title': 'БОГИНЯ СМЕРТИ МЕРТВА',
    'epilogue.deathgoddess.1': 'Она не пала так, как падает смертное.\nОна погасла - как гаснет свеча в комнате,\nгде никто не замечал, что другого света нет.',
    'epilogue.deathgoddess.2': 'Лимб уже никогда не будет прежним.\nОн держался на единственной уверенности:\nвсё, что входит в него, однажды уходит.\nВы убили эту уверенность.',
    'epilogue.deathgoddess.3': 'Смерти - такой, какой её знали, - больше нет.\nДверь, которую она стерегла, всё ещё на месте.\nНо у двери больше никто не стоит.',
    'epilogue.deathgoddess.4': 'Что теперь ждёт вас после последнего вздоха?\nНе её руки. Не её вуаль. Не её нити.\nЧто-то иное. Или ничто. Или снова вы - навсегда.\nНе осталось никого, кто бы знал.',
    'epilogue.deathgoddess.5': 'Чем станет мир, в котором ничто не может закончиться?\nЗатянутся ли раны, если им больше некуда спешить?\nЧего стоит клятва, если нельзя умереть, не сдержав её?\nЧего стоит любовь, которой больше не нужна смелость?',
    'epilogue.deathgoddess.6': 'Старикам был обещан покой.\nСкорбящим - встреча.\nЖестоким - расплата.\nОбещала она. Кто теперь сдержит эти обещания?',
    'epilogue.deathgoddess.7': 'Быть может, смерть никогда не была врагом.\nБыть может, она была краем, придававшим всему форму,\nтишиной, в которой только и слышна музыка.\nВы это узнаете. У вас, как ни у кого, теперь есть время.',
    'epilogue.deathgoddess.8': 'Где-то за разорванным небом закрылось око.\nВозможно, оно откроется снова. Возможно, оно принадлежит тому, что придёт следом.\nОно видело, что вы сделали, и не остановило вас.\nСпросите себя - почему.',
    'epilogue.deathgoddess.9': 'В Лимбе теперь тихо.\nОн ждёт, чтобы узнать, чем он стал.\nЖдёте и вы.',
    'epilogue.deathgoddess.end': 'Даже у вечности есть конец.\nЗа то, что начнётся после, отвечать вам.',
    'epilogue.deathgoddess.credits.name': 'БОГИНЯ СМЕРТИ',
    'epilogue.deathgoddess.credits.author': 'Мод: DENTOMAS102',
    'epilogue.deathgoddess.credits.thanks': 'Спасибо за игру.',
    'epilogue.deathgoddess.skip': 'Esc - выйти',
}


def update(path, values):
    with open(path, encoding='utf-8') as file:
        data = json.load(file)
    data.update(values)
    with open(path, 'w', encoding='utf-8') as file:
        file.write(json.dumps(data, ensure_ascii=False, indent=2) + '\n')


def main():
    en = dict(EN)
    ru = dict(RU)
    sounds = {}
    for name, (english, russian) in SOUNDS.items():
        key = 'subtitles.deathgoddess.goddess_of_death.' + name
        en[key] = english
        ru[key] = russian
        sounds['entity.goddess_of_death.' + name] = {'subtitle': key, 'sounds': ['deathgoddess:goddess/' + name]}
    sounds['music.goddess_of_death.epilogue'] = {'sounds': [{'name': 'deathgoddess:music/epilogue', 'stream': True}]}
    update(os.path.join(BASE, 'lang', 'en_us.json'), en)
    update(os.path.join(BASE, 'lang', 'ru_ru.json'), ru)
    update(os.path.join(BASE, 'sounds.json'), sounds)
    print('language and sound definitions written')


if __name__ == '__main__':
    main()
